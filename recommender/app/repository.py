"""数据访问层：MySQL 读菜谱，Redis 读行为 ZSet。

依赖是可选导入：未安装 pymysql/redis 或连接失败时优雅降级为空数据，
这样推荐引擎的单测不依赖外部服务，服务在本地也能先启动。
"""
from __future__ import annotations

import logging
from typing import Iterable

from .config import Settings
from .models import Post

logger = logging.getLogger(__name__)


class Repository:
    def __init__(self, settings: Settings):
        self.settings = settings
        self._mysql = None
        self._redis = None
        self.mysql_ok = False
        self.redis_ok = False

    # ---- MySQL ----
    def _connect_mysql(self):
        if self._mysql is not None:
            return self._mysql
        try:
            import pymysql  # type: ignore

            # DB_URL 形如 mysql+pymysql://user:pass@host:port/db
            url = self.settings.db_url
            scheme = "mysql+pymysql://"
            rest = url.split(scheme, 1)[1] if scheme in url else url.split("://", 1)[-1]
            userinfo, hostdb = rest.split("@", 1)
            user, password = userinfo.split(":", 1)
            hostport, database = hostdb.split("/", 1)
            if ":" in hostport:
                host, port = hostport.split(":", 1)
            else:
                host, port = hostport, "3306"
            self._mysql = pymysql.connect(
                host=host,
                port=int(port),
                user=user,
                password=password,
                database=database.split("?", 1)[0],
                charset="utf8mb4",
                connect_timeout=3,
                cursorclass=pymysql.cursors.DictCursor,
                autocommit=True,
            )
            self.mysql_ok = True
        except Exception as exc:  # noqa: BLE001
            logger.warning("MySQL 不可用，降级为空数据: %s", exc)
            self._mysql = None
        return self._mysql

    def all_posts(self) -> list[Post]:
        conn = self._connect_mysql()
        if conn is None:
            return []
        try:
            with conn.cursor() as cur:
                cur.execute(
                    "SELECT id, title, user_id, ingredient, nutrition, type, likes, "
                    "create_time FROM post"
                )
                rows = cur.fetchall() or []
            return [
                Post(
                    id=int(r["id"]),
                    title=str(r.get("title") or ""),
                    user_id=int(r.get("user_id") or 0),
                    ingredient=str(r.get("ingredient") or ""),
                    nutrition=str(r.get("nutrition") or ""),
                    type=int(r.get("type") or 0),
                    likes=int(r.get("likes") or 0),
                    create_time=str(r.get("create_time") or ""),
                )
                for r in rows
            ]
        except Exception as exc:  # noqa: BLE001
            logger.warning("读取菜谱失败，降级为空: %s", exc)
            return []

    # ---- Redis ----
    def _connect_redis(self):
        if self._redis is not None:
            return self._redis
        try:
            import redis  # type: ignore

            self._redis = redis.Redis(
                host=self.settings.redis_host,
                port=self.settings.redis_port,
                db=self.settings.redis_db,
                socket_connect_timeout=2,
                decode_responses=True,
            )
            self._redis.ping()
            self.redis_ok = True
        except Exception as exc:  # noqa: BLE001
            logger.warning("Redis 不可用，降级为空行为: %s", exc)
            self._redis = None
        return self._redis

    @staticmethod
    def _user_action_key(action: str, user_id: int) -> str:
        # 对齐后端 RedisKeyUtil.getUserActionKey：action:user:{action}:{userId}:1
        return f"action:user:{action}:{user_id}:1"

    def user_behaviors(self, user_id: int, actions: Iterable[str]) -> dict[str, dict[int, float]]:
        """返回 {action: {post_id: timestamp}}，timestamp 用于时间衰减。"""
        result: dict[str, dict[int, float]] = {}
        conn = self._connect_redis()
        if conn is None:
            return result
        for action in actions:
            try:
                raw = conn.zrange(self._user_action_key(action, user_id), 0, -1, withscores=True)
                result[action] = {int(member): float(score) for member, score in raw}
            except Exception as exc:  # noqa: BLE001
                logger.warning("读取行为 %s 失败: %s", action, exc)
                result[action] = {}
        return result

    def global_action_scores(self, actions: Iterable[str], entity_type: int = 1) -> dict[int, float]:
        """全局热度：按 action:entity:{action}:{type}:{id} 的 ZCARD 累加加权。"""
        conn = self._connect_redis()
        if conn is None:
            return {}
        scores: dict[int, float] = {}
        try:
            # 用 SCAN 找 entity key，避免 KEYS 阻塞
            pattern = f"action:entity:*:{entity_type}:*"
            for key in conn.scan_iter(match=pattern, count=500):
                parts = key.split(":")
                if len(parts) < 5:
                    continue
                action = parts[2]
                try:
                    post_id = int(parts[4])
                except ValueError:
                    continue
                w = self.settings.action_weights.get(action, 0.0)
                if w <= 0:
                    continue
                cnt = conn.zcard(key) or 0
                scores[post_id] = scores.get(post_id, 0.0) + w * cnt
        except Exception as exc:  # noqa: BLE001
            logger.warning("读取全局热度失败: %s", exc)
        return scores

    def health(self) -> tuple[bool, bool]:
        self._connect_mysql()
        self._connect_redis()
        return self.mysql_ok, self.redis_ok
