package com.weiyun.food.common.config;

import org.springframework.stereotype.Component;

/**
 * Redis Key 统一生成。避免旧项目散落的字符串拼接。
 *
 * <pre>
 * action:entity:{action}:{entityType}:{entityId} -> ZSet(userId, timestamp)
 * action:user:{action}:{userId}:{entityType}    -> ZSet(entityId, timestamp)
 * action:count:{action}:{entityUserId}          -> String(count)
 * user:cache:{userId}                           -> User JSON
 * </pre>
 */
@Component
public class RedisKeyUtil {

    private static final String ACTION_PREFIX = "action:";
    private static final String USER_CACHE = "user:cache:";
    private static final String JWT_BLACKLIST = "jwt:blacklist:";
    /** 行为数据保留 30 天，避免旧版永久堆积。 */
    public static final long ACTION_TTL_SECONDS = 30L * 24 * 3600;

    public String getEntityActionKey(String action, int entityType, long entityId) {
        return ACTION_PREFIX + "entity:" + action + ":" + entityType + ":" + entityId;
    }

    public String getUserActionKey(String action, long userId, int entityType) {
        return ACTION_PREFIX + "user:" + action + ":" + userId + ":" + entityType;
    }

    public String getEntityUserCountKey(String action, long entityUserId) {
        return ACTION_PREFIX + "count:" + action + ":" + entityUserId;
    }

    public String getUserCacheKey(long userId) {
        return USER_CACHE + userId;
    }

    public String getJwtBlacklistKey(String jti) {
        return JWT_BLACKLIST + jti;
    }
}
