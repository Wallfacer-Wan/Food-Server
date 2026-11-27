package com.weiyun.food.config;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 9:10
 * @Version:v1.0
 */
public class RedisKeyUtil {
    private static final String SPLIT = ":";
    private static final String PREFIX_ENTITY_LIKE = "like:entity";
    private static final String PREFIX_USER_LIKE = "like:user";
    private static final String PREFIX_FOLLOWEE = "followee";
    private static final String PREFIX_FOLLOWER = "follower";
    private static final String PREFIX_TICKET = "ticket";
    private static final String PREFIX_USER = "user";

    private static final String PREFIX_ENTITY = "entity";

    private static final String PREFIX_RECOMMEND = "recommend";

    // 用户
    public static String getUserKey(int userId) {
        return PREFIX_USER + SPLIT + userId;
    }

    // 登录凭证
    // ticket:token -> LoginTicket(int userId, String ticket, int status, Date expired)
    public static String getTicketKey(String ticket) {
        return PREFIX_TICKET + SPLIT + ticket;
    }

    // 某个实体的行为用户
    // action:entity:entityType:entityId -> set (userId)
    // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
    public static String getEntityActionKey(String action, int entityType, int entityId) {
        return action + SPLIT + PREFIX_ENTITY + SPLIT + entityType + SPLIT + entityId;
    }

    // 某个用户的被行为总数
    // action:user:userId -> int
    public static String getEntityUserActionKey(String action, int userId) {
        return action + SPLIT + PREFIX_USER + SPLIT + userId;
    }


    // 某个用户的行为实体
    // action:user:userId:entityType -> zset(entityId,now)
    // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
    public static String getUserActionKey(String action, int userId, int entityType) {
        return action + SPLIT + PREFIX_USER + SPLIT + userId + SPLIT + entityType;
    }

    // 某个实体的赞
    // like:entity:entityType:entityId -> set (userId)
    // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
    public static String getEntityLikeKey(int entityType, int entityId) {
        return PREFIX_ENTITY_LIKE + SPLIT + entityType + SPLIT + entityId;
    }

    // 某个用户的赞
    // like:user:userId -> int
    public static String getUserLikeKey(int userId) {
        return PREFIX_USER_LIKE + SPLIT + userId;
    }

    // 某个用户关注的实体
    // followee:userId:entityType -> zset(entityId,now)
    // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
    public static String getFolloweeKey(int userId, int entityType) {
        return PREFIX_FOLLOWEE + SPLIT + userId + SPLIT + entityType;
    }

    // 某个实体拥有的粉丝
    // follower:entityType:entityId -> zset(userId,now)
    // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
    public static String getFollowerKey(int entityTpye, int entityId) {
        return PREFIX_FOLLOWER + SPLIT + entityTpye + SPLIT + entityId;
    }

    // 推荐列表
    // recommend:userId:entityType -> zset(entityId,score)
    // entityType(1:食谱, 2:直播, 3:评论, 0:用户)
    public static String getRecommendKey(int userId, int entityType) {
        return PREFIX_RECOMMEND + SPLIT + userId + SPLIT + entityType;
    }

}
