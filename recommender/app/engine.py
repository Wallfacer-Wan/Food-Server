"""推荐引擎：召回 → 粗排 → 精排 → 重排。

设计对齐行业对标结论：
- 跟做信号（collect/coin）权重最高
- 时间衰减抑制陈旧行为
- 新菜谱保底曝光防马太效应
- 重排做多样性 + 过敏原硬过滤

算法函数是纯函数，便于离线单测与调参；数据由 Repository 注入。
"""
from __future__ import annotations

import math
import time
from dataclasses import dataclass

from .config import Settings
from .models import Post, RecommendItem


@dataclass
class Engine:
    settings: Settings

    # ---------- 召回 ----------
    def content_candidates(
        self, posts: dict[int, Post], behaviors: dict[str, dict[int, float]]
    ) -> set[int]:
        """内容召回：与用户历史行为菜谱同 type / 食材词有交集的菜谱。"""
        interacted = set()
        for scores in behaviors.values():
            interacted.update(scores.keys())

        seed_types: set[int] = set()
        seed_ingredients: set[str] = set()
        for pid in interacted:
            p = posts.get(pid)
            if not p:
                continue
            seed_types.add(p.type)
            # 中文无空格分隔，按常见分隔符切词；也保留整串便于完全匹配
            for token in _split_ingredients(p.ingredient):
                seed_ingredients.add(token)

        candidates: set[int] = set()
        for pid, p in posts.items():
            if pid in interacted:
                continue
            if p.type in seed_types and seed_types:
                candidates.add(pid)
                continue
            if seed_ingredients and _split_ingredients(p.ingredient) & seed_ingredients:
                candidates.add(pid)
        return candidates

    def cf_candidates(
        self,
        behaviors: dict[str, dict[int, float]],
        all_user_behaviors: dict[int, dict[str, dict[int, float]]],
        current_user: int,
    ) -> set[int]:
        """UserCF 召回：找行为集合最相似的 N 个用户，取其点赞/跟做的菜谱。

        all_user_behaviors 由上层传入（用于单测注入）；生产环境可由 Repository
        按用户批量加载。采用 Jaccard 相似度，简单稳定且无需额外依赖。
        """
        target = _positive_items(behaviors)
        if not target:
            return set()

        scored: list[tuple[float, int]] = []
        for uid, other in all_user_behaviors.items():
            if uid == current_user:
                continue
            pos = _positive_items(other)
            if not pos:
                continue
            inter = len(target & pos)
            if inter == 0:
                continue
            jac = inter / len(target | pos)
            scored.append((jac, uid))
        scored.sort(reverse=True)

        candidates: set[int] = set()
        for _, uid in scored[:20]:
            for action in ("collect", "coin", "like"):
                candidates.update(all_user_behaviors[uid].get(action, {}).keys())
        return candidates - target

    # ---------- 粗排 ----------
    def coarse_score(
        self,
        pid: int,
        behaviors: dict[str, dict[int, float]],
        now_ms: float | None = None,
    ) -> float:
        """行为加权分：Σ 权重 × 时间衰减；跟做信号天然权重更高。"""
        now = now_ms if now_ms is not None else time.time() * 1000
        half_life_ms = self.settings.half_life_days * 24 * 3600 * 1000
        total = 0.0
        for action, scores in behaviors.items():
            w = self.settings.action_weights.get(action, 0.0)
            if w <= 0 or pid not in scores:
                continue
            age = max(0.0, now - scores[pid])
            decay = math.pow(0.5, age / half_life_ms) if half_life_ms > 0 else 1.0
            total += w * decay
        return total

    # ---------- 精排 ----------
    def fine_score(self, post: Post | None, coarse: float, now_ms: float | None = None) -> float:
        """精排：热度归一 + 新菜谱保底加权。"""
        score = coarse
        if post is not None:
            # 点赞数做对数压缩，避免爆款无限霸榜
            score += math.log1p(max(0, post.likes)) * 0.1
            age_days = _post_age_days(post, now_ms)
            if 0 <= age_days <= self.settings.fresh_days:
                score *= self.settings.fresh_boost
        return score

    # ---------- 重排 ----------
    def rerank(self, items: list[RecommendItem], posts: dict[int, Post]) -> list[RecommendItem]:
        """重排：过敏原硬过滤 + 同作者多样性限流。"""
        allergens = _allergens_from_env()
        if allergens:
            items = [
                it
                for it in items
                if not _contains_allergen(posts.get(it.post_id), allergens)
            ]

        seen_author: dict[int, int] = {}
        result: list[RecommendItem] = []
        for it in items:
            p = posts.get(it.post_id)
            author = p.user_id if p else -it.post_id  # 无元数据时按 id 兜底区分
            used = seen_author.get(author, 0)
            if used < self.settings.max_per_author:
                result.append(it)
                seen_author[author] = used + 1
        return result

    # ---------- 编排 ----------
    def recommend(
        self,
        user_id: int,
        posts: dict[int, Post],
        behaviors: dict[str, dict[int, float]],
        global_scores: dict[int, float] | None = None,
        all_user_behaviors: dict[int, dict[str, dict[int, float]]] | None = None,
        top_n: int | None = None,
    ) -> tuple[list[RecommendItem], dict[str, int]]:
        n = min(top_n or self.settings.default_top_n, self.settings.max_top_n)
        now = time.time() * 1000

        interacted = set()
        for scores in behaviors.values():
            interacted.update(scores.keys())

        # 1. 多路召回
        content = self.content_candidates(posts, behaviors)
        cf = (
            self.cf_candidates(behaviors, all_user_behaviors or {}, user_id)
            if all_user_behaviors
            else set()
        )
        hot = set()
        if global_scores:
            hot = {
                pid
                for pid, _ in sorted(global_scores.items(), key=lambda kv: kv[1], reverse=True)[
                    : self.settings.recall_size
                ]
            }
        candidates = (content | cf | hot) - interacted
        # 冷启动：用户无任何行为时，用热门 + 新菜谱打底
        if not candidates and not interacted:
            candidates = set(posts.keys())

        debug = {
            "content": len(content),
            "cf": len(cf),
            "hot": len(hot),
            "candidates": len(candidates),
        }

        # 2. 粗排 + 3. 精排
        scored: list[RecommendItem] = []
        for pid in candidates:
            coarse = self.coarse_score(pid, behaviors, now)
            # 热门召回的菜谱用户未必交互过，给一个基础分让它有机会被精排
            if pid in hot and coarse == 0:
                coarse = (global_scores or {}).get(pid, 0.0) * 0.01
            fine = self.fine_score(posts.get(pid), coarse, now)
            reason = _reason(pid, content, cf, hot)
            scored.append(RecommendItem(post_id=pid, score=round(fine, 4), reason=reason))

        scored.sort(key=lambda it: it.score, reverse=True)
        top = scored[: self.settings.recall_size]

        # 4. 重排
        final = self.rerank(top, posts)[:n]
        debug["final"] = len(final)
        return final, debug


# ---------- 纯函数工具 ----------

def _split_ingredients(text: str) -> set[str]:
    if not text:
        return set()
    sep = ",，、;；/ \t"
    tokens = {t.strip() for t in _split_by_seps(text, sep) if t.strip()}
    tokens.add(text.strip())
    return tokens


def _split_by_seps(text: str, seps: str) -> list[str]:
    buf: list[str] = []
    cur: list[str] = []
    for ch in text:
        if ch in seps:
            if cur:
                buf.append("".join(cur))
                cur = []
        else:
            cur.append(ch)
    if cur:
        buf.append("".join(cur))
    return buf


def _positive_items(behaviors: dict[str, dict[int, float]]) -> set[int]:
    items: set[int] = set()
    for action in ("like", "collect", "coin", "share"):
        items.update(behaviors.get(action, {}).keys())
    return items


def _post_age_days(post: Post, now_ms: float | None) -> float:
    """从 create_time 字符串粗略解析天数；解析失败视为较旧（不给保底）。"""
    if not post.create_time:
        return 1e9
    try:
        from datetime import datetime

        fmt_candidates = ("%Y-%m-%d %H:%M:%S", "%Y-%m-%dT%H:%M:%S", "%Y-%m-%d")
        dt = None
        for fmt in fmt_candidates:
            try:
                dt = datetime.strptime(post.create_time[:19], fmt)
                break
            except ValueError:
                continue
        if dt is None:
            return 1e9
        now = (now_ms if now_ms is not None else time.time() * 1000) / 1000
        return max(0.0, (now - dt.timestamp()) / 86400)
    except Exception:  # noqa: BLE001
        return 1e9


def _allergens_from_env() -> set[str]:
    import os

    raw = os.getenv("ALLERGENS", "")
    return {t.strip() for t in raw.split(",") if t.strip()}


def _contains_allergen(post: Post | None, allergens: set[str]) -> bool:
    if post is None:
        return False
    text = f"{post.ingredient} {post.title} {post.nutrition}"
    return any(a in text for a in allergens)


def _reason(pid, content: set[int], cf: set[int], hot: set[int]) -> str:
    tags = []
    if pid in content:
        tags.append("content")
    if pid in cf:
        tags.append("cf")
    if pid in hot:
        tags.append("hot")
    return "+".join(tags) or "coldstart"
