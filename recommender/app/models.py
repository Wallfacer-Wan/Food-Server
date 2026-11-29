"""API 数据模型（Pydantic）。"""
from __future__ import annotations

from pydantic import BaseModel, Field


class Post(BaseModel):
    """菜谱特征，由数据层从 MySQL 读出。"""

    id: int
    title: str = ""
    user_id: int = 0
    ingredient: str = ""
    nutrition: str = ""
    type: int = 0
    likes: int = 0
    create_time: str = ""


class RecommendItem(BaseModel):
    post_id: int
    score: float
    reason: str = ""


class RecommendResponse(BaseModel):
    user_id: int
    items: list[RecommendItem]
    # 召回各路贡献，便于观测/调参
    debug: dict[str, int] = Field(default_factory=dict)


class HealthResponse(BaseModel):
    status: str
    mysql: bool
    redis: bool
