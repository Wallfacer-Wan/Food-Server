package com.weiyun.food.service.impl;

import com.weiyun.food.config.RedisKeyUtil;
import com.weiyun.food.pojo.Post;
import com.weiyun.food.pojo.User;
import com.weiyun.food.service.ActionService;
import com.weiyun.food.service.PostService;
import com.weiyun.food.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 9:50
 * @Version:v1.0
 */
@Service
public class ActionServiceImpl implements ActionService {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private UserService userService;

    @Autowired
    private PostService postService;

    @Override
    public void action(String action, int userId, int entityType, int entityId, int entityUserId) {
        redisTemplate.execute(new SessionCallback() {
            @Override
            public Object execute(RedisOperations redisOperations) throws DataAccessException {

                // 某个实体的行为用户
                // action:entity:entityType:entityId -> zset(userId,now)
                // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
                String entityActionKey = RedisKeyUtil.getEntityActionKey(action, entityType, entityId);

                // 某个用户的行为实体
                // action:user:userId:entityType -> zset(entityId,now)
                // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
                String userActionKey = RedisKeyUtil.getUserActionKey(action, userId, entityType);

                // 某个用户的被行为数
                // action:user:entityUserId -> int
                String userActionCountKey = RedisKeyUtil.getEntityUserActionKey(action, entityUserId);

                Boolean isMember = redisTemplate.opsForZSet().score(entityActionKey, String.valueOf(userId)) != null;

                redisOperations.multi();

                if ("click".equals(action)) {
                    redisOperations.opsForZSet().add(entityActionKey, String.valueOf(userId), System.currentTimeMillis());
                    redisOperations.opsForZSet().add(userActionKey, String.valueOf(entityId), System.currentTimeMillis());
                    redisOperations.opsForValue().increment(userActionCountKey);
                } else {
                    if (isMember) {
                        redisOperations.opsForZSet().remove(entityActionKey, String.valueOf(userId));
                        redisOperations.opsForZSet().remove(userActionKey, String.valueOf(entityId));
                        redisOperations.opsForValue().decrement(userActionCountKey);
                    } else {
                        redisOperations.opsForZSet().add(entityActionKey, String.valueOf(userId), System.currentTimeMillis());
                        redisOperations.opsForZSet().add(userActionKey, String.valueOf(entityId), System.currentTimeMillis());
                        redisOperations.opsForValue().increment(userActionCountKey);
                    }
                }

                return redisOperations.exec();
            }
        });
    }

    @Override
    public long findEntityActionCount(String action, int entityType, int entityId) {
        String entityActionKey = RedisKeyUtil.getEntityActionKey(action, entityType, entityId);
        return redisTemplate.opsForZSet().zCard(entityActionKey);
    }

    @Override
    public long findUserActionCount(String action, int userId, int entityType) {
        String userActionKey = RedisKeyUtil.getUserActionKey(action, userId, entityType);
        return redisTemplate.opsForZSet().zCard(userActionKey);
    }

    @Override
    public int findEntityActionStatus(String action, int userId, int entityType, int entityId) {
        String entityActionKey = RedisKeyUtil.getEntityActionKey(action, entityType, entityId);
        return redisTemplate.opsForZSet().score(entityActionKey, String.valueOf(userId)) != null ? 1 : 0;
    }

    @Override
    public int findEntityUserActionCount(String action, int entityUserId) {
        String userActionCountKey = RedisKeyUtil.getEntityUserActionKey(action, entityUserId);
        String count = redisTemplate.opsForValue().get(userActionCountKey);
        return count == null ? 0 : Integer.parseInt(count);
    }

    @Override
    public List<Map<String, Object>> findEntityAction(String action, int entityType, int entityId) {
        String entityActionKey = RedisKeyUtil.getEntityActionKey(action, entityType, entityId);
        Set<String> targetIds = redisTemplate.opsForZSet().reverseRange(entityActionKey, 0, -1);

        if (targetIds == null) {
            return null;
        }

        List<Map<String, Object>> list = new ArrayList<>();

        if ("follow".equals(action) && entityType == 0) {
            for (String targetId : targetIds) {
                Map<String, Object> map = new HashMap<>();
                User user = userService.getById(Integer.parseInt(targetId));
                map.put("user", user);
                Double score = redisTemplate.opsForZSet().score(entityActionKey, targetId);
                map.put("actiontime", new Date(score.longValue()));
                list.add(map);
            }
            return list;
        }

        return list;
    }

    @Override
    public List<Map<String, Object>> findUserAction(String action, int userId, int entityType) {
        String userActionKey = RedisKeyUtil.getUserActionKey(action, userId, entityType);
        Set<String> targetIds = redisTemplate.opsForZSet().reverseRange(userActionKey, 0, -1);

        if (targetIds == null) {
            return null;
        }

        List<Map<String, Object>> list = new ArrayList<>();

        if ("click".equals(action) && entityType == 1) {
            for (String targetId : targetIds) {
                Map<String, Object> map = new HashMap<>();
                Post post = postService.getById(Integer.parseInt(targetId));
                if (post != null) {
                    map.put("post", post);
                }
                Double score = redisTemplate.opsForZSet().score(userActionKey, targetId);
                map.put("actiontime", new Date(score.longValue()));
                list.add(map);
            }

            return list;
        }

        if ("collect".equals(action) && entityType == 1) {
            for (String targetId : targetIds) {
                Map<String, Object> map = new HashMap<>();
                Post post = postService.getById(Integer.parseInt(targetId));
                if (post != null) {
                    map.put("post", post);
                }
                Double score = redisTemplate.opsForZSet().score(userActionKey, targetId);
                map.put("actiontime", new Date(score.longValue()));
                list.add(map);
            }

            return list;
        }

        if ("follow".equals(action) && entityType == 0) {
            for (String targetId : targetIds) {
                Map<String, Object> map = new HashMap<>();
                User user = userService.getById(Integer.parseInt(targetId));
                if (user != null) {
                    map.put("user", user);
                }
                Double score = redisTemplate.opsForZSet().score(userActionKey, targetId);
                map.put("actiontime", new Date(score.longValue()));
                list.add(map);
            }

            return list;
        }
        return list;
    }
}
