package com.weiyun.food.service;

import java.util.List;
import java.util.Map;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 15:28
 * @Version:v1.0
 */
public interface FollowService {
    // 关注
    void follow(int userId, int entityType, int entityId);

    // 取消关注
    void unfollow(int userId, int entityType, int entityId);

    // 查询关注的实体数量
    long findFolloweeCount(int userId, int entityType);

    // 查询实体的粉丝数量
    long findFollowerCount(int entityType, int entityId);

    // 查询当前用户是否已关注该实体
    boolean hasFollowed(int userId, int entityType, int entityId);

    // 查询某用户关注的人
    List<Map<String, Object>> findFollowees(int userId, int offset, int limit);

    // 查询某用户的粉丝
    List<Map<String, Object>> findFollowers(int userId, int offset, int limit);
}
