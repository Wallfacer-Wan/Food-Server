"""推荐服务配置：全部走环境变量，便于 Docker / CI 注入。"""
from __future__ import annotations

import os
from dataclasses import dataclass, field


def _int(name: str, default: int) -> int:
    try:
        return int(os.getenv(name, str(default)))
    except ValueError:
        return default


def _float(name: str, default: float) -> float:
    try:
        return float(os.getenv(name, str(default)))
    except ValueError:
        return default


@dataclass(frozen=True)
class Settings:
    """服务运行时配置。"""

    # HTTP
    host: str = field(default_factory=lambda: os.getenv("RECOMMENDER_HOST", "0.0.0.0"))
    port: int = field(default_factory=lambda: _int("RECOMMENDER_PORT", 8000))

    # 数据源：MySQL 只读，Redis 读行为 ZSet
    db_url: str = field(
        default_factory=lambda: os.getenv(
            "DB_URL", "mysql+pymysql://root:123456@localhost:3306/food"
        )
    )
    redis_host: str = field(default_factory=lambda: os.getenv("REDIS_HOST", "localhost"))
    redis_port: int = field(default_factory=lambda: _int("REDIS_PORT", 6379))
    redis_db: int = field(default_factory=lambda: _int("REDIS_DB", 0))

    # 召回/排序参数
    recall_size: int = field(default_factory=lambda: _int("RECALL_SIZE", 200))
    default_top_n: int = field(default_factory=lambda: _int("DEFAULT_TOP_N", 20))
    max_top_n: int = field(default_factory=lambda: _int("MAX_TOP_N", 100))
    # 行为权重：跟做(collect/coin)权重最高，对齐行业对标结论
    action_weights: dict[str, float] = field(
        default_factory=lambda: {
            "click": _float("W_CLICK", 1.0),
            "like": _float("W_LIKE", 2.0),
            "collect": _float("W_COLLECT", 5.0),  # 跟做信号，最高
            "coin": _float("W_COIN", 4.0),  # 跟做信号
            "share": _float("W_SHARE", 3.0),
        }
    )
    # 时间衰减半衰期（天）：越久行为影响越小
    half_life_days: float = field(default_factory=lambda: _float("HALF_LIFE_DAYS", 14.0))
    # 新菜谱保底曝光：发布 N 天内的菜谱获得加权，防马太效应
    fresh_days: float = field(default_factory=lambda: _float("FRESH_DAYS", 7.0))
    fresh_boost: float = field(default_factory=lambda: _float("FRESH_BOOST", 1.35))
    # 重排：同一作者最多几篇进入最终结果（多样性）
    max_per_author: int = field(default_factory=lambda: _int("MAX_PER_AUTHOR", 3))


settings = Settings()
