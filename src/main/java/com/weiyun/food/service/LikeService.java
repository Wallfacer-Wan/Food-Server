package com.weiyun.food.service;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 9:41
 * @Version:v1.0
 */
public interface LikeService {
    //点赞
    /**
     * @Description:点赞
     * @Parameters:{userId:点赞用户，entityType:点赞类型，entityId:点赞物品，entityUserId:点赞物品作者}
     * */
    void like(int userId, int entityType, int entityId, int entityUserId);
    //查询某实体的点赞数量
    long findEntityLikeCount(int entityType, int entityId);
    //查询某人对某实体的点赞状态
    int findEntityLikeStatus(int userId, int entityType, int entityId);
    //查询某个用户获得的点赞数量
    int findUserLikeCount(int userId);
}
