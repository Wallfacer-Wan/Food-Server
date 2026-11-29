"""Food 推荐服务（FastAPI）。

独立进程，供 Java 后端通过 HTTP 调用。数据直连 MySQL/Redis，不可用时优雅降级。
"""
from __future__ import annotations

from contextlib import asynccontextmanager

from fastapi import FastAPI, Query
from fastapi.middleware.cors import CORSMiddleware

from .config import settings
from .engine import Engine
from .models import HealthResponse, RecommendResponse
from .repository import Repository

repository = Repository(settings)
engine = Engine(settings)


@asynccontextmanager
async def lifespan(app: FastAPI):
    # 启动时探测一次数据源，日志可读
    mysql_ok, redis_ok = repository.health()
    app.state.mysql_ok = mysql_ok
    app.state.redis_ok = redis_ok
    yield


app = FastAPI(title="Food Recommender", version="0.2.0", lifespan=lifespan)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.get("/health", response_model=HealthResponse)
def health():
    mysql_ok, redis_ok = repository.health()
    return HealthResponse(
        status="ok" if (mysql_ok or redis_ok) else "degraded",
        mysql=mysql_ok,
        redis=redis_ok,
    )


@app.get("/api/recommend", response_model=RecommendResponse)
def recommend(
    userId: int = Query(..., alias="userId", ge=1),
    size: int = Query(10, ge=1, le=100),
):
    posts_list = repository.all_posts()
    posts = {p.id: p for p in posts_list}
    actions = list(settings.action_weights.keys())
    behaviors = repository.user_behaviors(userId, actions)
    global_scores = repository.global_action_scores(actions)

    items, debug = engine.recommend(
        user_id=userId,
        posts=posts,
        behaviors=behaviors,
        global_scores=global_scores,
        all_user_behaviors=None,  # 生产可由 Repository 扩展批量加载；单测覆盖该路径
        top_n=size,
    )
    return RecommendResponse(user_id=userId, items=items, debug=debug)


@app.get("/api/recommend/hot", response_model=RecommendResponse)
def hot(size: int = Query(10, ge=1, le=100)):
    """热门兜底：无用户上下文时的热门菜谱。"""
    posts = {p.id: p for p in repository.all_posts()}
    actions = list(settings.action_weights.keys())
    global_scores = repository.global_action_scores(actions)
    if not global_scores:
        global_scores = {p.id: float(p.likes) for p in posts.values()}

    items, debug = engine.recommend(
        user_id=0,
        posts=posts,
        behaviors={},
        global_scores=global_scores,
        top_n=size,
    )
    return RecommendResponse(user_id=0, items=items, debug=debug)
