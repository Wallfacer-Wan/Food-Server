package com.weiyun.food.action.service;

import com.weiyun.food.action.enums.ActionType;
import com.weiyun.food.common.config.RedisKeyUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 行为服务：Redis ZSet 双向索引。
 *
 * <p>写操作用 MULTI/EXEC 包成原子事务：双向 ZSet + 计数 + TTL 要么全成功要么全失败，
 * 避免并发下出现"索引更新了但计数没更新"的半状态（旧版设计，P1 曾丢失，P1.5 恢复）。</p>
 *
 * <p>entityType：1=菜谱, 2=直播, 3=评论, 0=用户。</p>
 */
@Service
@RequiredArgsConstructor
public class ActionService {

    private final StringRedisTemplate redis;
    private final RedisKeyUtil keyUtil;

    /**
     * 触发行为。click 为累加（记录每次点击），其余为开关（再点取消）。
     *
     * @return 操作后的状态：1=已激活, 0=已取消
     */
    public int toggle(String action, long userId, int entityType, long entityId, long entityUserId) {
        String entityKey = keyUtil.getEntityActionKey(action, entityType, entityId);
        String userKey = keyUtil.getUserActionKey(action, userId, entityType);
        String countKey = keyUtil.getEntityUserCountKey(action, entityUserId);
        String uid = String.valueOf(userId);
        String eid = String.valueOf(entityId);

        boolean isMember = redis.opsForZSet().score(entityKey, uid) != null;
        boolean activate = ActionType.CLICK.getAction().equals(action) || !isMember;
        long now = System.currentTimeMillis();
        Duration ttl = Duration.ofSeconds(RedisKeyUtil.ACTION_TTL_SECONDS);

        redis.execute(new SessionCallback<Object>() {
            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            public Object execute(RedisOperations operations) throws DataAccessException {
                operations.multi();
                if (activate) {
                    operations.opsForZSet().add(entityKey, uid, now);
                    operations.opsForZSet().add(userKey, eid, now);
                    operations.opsForValue().increment(countKey);
                } else {
                    operations.opsForZSet().remove(entityKey, uid);
                    operations.opsForZSet().remove(userKey, eid);
                    operations.opsForValue().decrement(countKey);
                }
                operations.expire(entityKey, ttl);
                operations.expire(userKey, ttl);
                operations.expire(countKey, ttl);
                return operations.exec();
            }
        });
        return activate ? 1 : 0;
    }

    /** 某实体被某行为的次数。 */
    public long entityCount(String action, int entityType, long entityId) {
        Long size = redis.opsForZSet().zCard(keyUtil.getEntityActionKey(action, entityType, entityId));
        return size == null ? 0 : size;
    }

    /** 某用户发起某行为的实体数。 */
    public long userCount(String action, long userId, int entityType) {
        Long size = redis.opsForZSet().zCard(keyUtil.getUserActionKey(action, userId, entityType));
        return size == null ? 0 : size;
    }

    /** 当前用户对某实体的行为状态。 */
    public int status(String action, long userId, int entityType, long entityId) {
        return redis.opsForZSet().score(keyUtil.getEntityActionKey(action, entityType, entityId),
                String.valueOf(userId)) != null ? 1 : 0;
    }

    /** 某用户获得的某行为总数（被行为数）。 */
    public long receivedCount(String action, long entityUserId) {
        String v = redis.opsForValue().get(keyUtil.getEntityUserCountKey(action, entityUserId));
        return v == null ? 0 : Long.parseLong(v);
    }

    /** 一次性返回某实体的全部行为状态（供客户端渲染）。 */
    public Map<String, Object> batchStatus(int entityType, long entityId, long entityUserId, long userId) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (ActionType t : ActionType.values()) {
            if (t == ActionType.FOLLOW) {
                continue;
            }
            result.put(t.getAction() + "Count", entityCount(t.getAction(), entityType, entityId));
            result.put(t.getAction() + "Status", status(t.getAction(), userId, entityType, entityId));
        }
        result.put("followCount", entityCount(ActionType.FOLLOW.getAction(), 0, entityUserId));
        result.put("followStatus", status(ActionType.FOLLOW.getAction(), userId, 0, entityUserId));
        return result;
    }

    /** 取对某实体产生行为的用户 ID 列表（按时间倒序）。 */
    public Set<String> entityActors(String action, int entityType, long entityId) {
        return redis.opsForZSet().reverseRange(keyUtil.getEntityActionKey(action, entityType, entityId), 0, -1);
    }
}
