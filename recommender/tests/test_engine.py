"""推荐引擎单测：纯函数，不依赖 MySQL/Redis。"""
from __future__ import annotations

import os
import time

from app.config import Settings
from app.engine import Engine, _split_ingredients
from app.models import Post, RecommendItem


def make_settings(**overrides) -> Settings:
    base = dict(
        recall_size=50,
        default_top_n=10,
        max_top_n=100,
        half_life_days=14.0,
        fresh_days=7.0,
        fresh_boost=1.35,
        max_per_author=2,
    )
    base.update(overrides)
    return Settings(**base)


def post(pid: int, *, user_id: int = 1, type_: int = 0, ingredient: str = "鸡蛋",
         likes: int = 0, create_time: str = "") -> Post:
    return Post(
        id=pid,
        title=f"菜谱{pid}",
        user_id=user_id,
        ingredient=ingredient,
        type=type_,
        likes=likes,
        create_time=create_time,
    )


def test_coarse_score_weights_cook_signals_highest():
    engine = Engine(make_settings())
    now = time.time() * 1000
    behaviors = {
        "click": {1: now},
        "like": {2: now},
        "collect": {3: now},
        "coin": {4: now},
        "share": {5: now},
    }
    assert engine.coarse_score(1, behaviors, now) == 1.0
    assert engine.coarse_score(2, behaviors, now) == 2.0
    assert engine.coarse_score(3, behaviors, now) == 5.0  # 跟做最高
    assert engine.coarse_score(4, behaviors, now) == 4.0
    assert engine.coarse_score(5, behaviors, now) == 3.0


def test_time_decay_reduces_old_behavior():
    engine = Engine(make_settings(half_life_days=14.0))
    now = time.time() * 1000
    fourteen_days = 14 * 24 * 3600 * 1000
    fresh = engine.coarse_score(1, {"like": {1: now}}, now)
    stale = engine.coarse_score(1, {"like": {1: now - fourteen_days}}, now)
    assert fresh == 2.0
    assert abs(stale - 1.0) < 1e-6  # 一个半衰期衰减一半


def test_fresh_post_gets_boost():
    engine = Engine(make_settings(fresh_days=7.0, fresh_boost=1.35))
    now_ms = time.time() * 1000
    now_str = time.strftime("%Y-%m-%d %H:%M:%S", time.localtime(now_ms / 1000))
    fresh = post(1, likes=10, create_time=now_str)
    old = post(2, likes=10, create_time="2020-01-01 00:00:00")
    assert engine.fine_score(fresh, 2.0, now_ms) > engine.fine_score(old, 2.0, now_ms)


def test_allergen_hard_filter():
    os.environ["ALLERGENS"] = "花生,虾"
    try:
        engine = Engine(make_settings())
        posts = {
            1: post(1, ingredient="花生,鸡蛋"),
            2: post(2, ingredient="番茄,鸡蛋"),
            3: post(3, ingredient="虾仁,葱"),
        }
        items = [
            RecommendItem(post_id=1, score=10),
            RecommendItem(post_id=2, score=5),
            RecommendItem(post_id=3, score=1),
        ]
        result = engine.rerank(items, posts)
        assert [it.post_id for it in result] == [2]
    finally:
        os.environ.pop("ALLERGENS", None)


def test_rerank_limits_per_author():
    os.environ.pop("ALLERGENS", None)
    engine = Engine(make_settings(max_per_author=1))
    posts = {1: post(1, user_id=9), 2: post(2, user_id=9), 3: post(3, user_id=10)}
    items = [
        RecommendItem(post_id=1, score=9),
        RecommendItem(post_id=2, score=8),
        RecommendItem(post_id=3, score=7),
    ]
    result = engine.rerank(items, posts)
    assert [it.post_id for it in result] == [1, 3]


def test_content_candidates_excludes_interacted_and_matches_type():
    engine = Engine(make_settings())
    posts = {
        1: post(1, type_=5),  # 已交互
        2: post(2, type_=5),  # 同类型 -> 召回
        3: post(3, type_=9, ingredient="玉米"),
        4: post(4, type_=9, ingredient="苞谷"),  # 食材别名命中
    }
    behaviors = {"like": {1: time.time() * 1000}, "collect": {3: time.time() * 1000}}
    candidates = engine.content_candidates(posts, behaviors)
    assert 1 not in candidates
    assert 2 in candidates
    assert 4 in candidates  # 玉米/苞谷同组


def test_recommend_coldstart_uses_all_posts():
    engine = Engine(make_settings(default_top_n=3))
    posts = {i: post(i, user_id=i) for i in range(1, 6)}
    items, debug = engine.recommend(user_id=42, posts=posts, behaviors={}, top_n=3)
    assert len(items) == 3
    assert debug["candidates"] >= 3


def test_split_ingredients():
    assert _split_ingredients("番茄,西红柿、鸡蛋") >= {"番茄", "西红柿", "鸡蛋"}
