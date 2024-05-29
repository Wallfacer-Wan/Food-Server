package com.weiyun.food.service;

import java.util.List;
import java.util.Map;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 9:41
 * @Version:v1.0
 */
public interface ActionService {

    /**
     * @Description:行为
     * @Parameters:{userId:行为用户，entityType:行为类型，entityId:行为物品，entityUserId:行为物品作者}
     */
    //行为
    void action(String action, int userId, int entityType, int entityId, int entityUserId);

    //查询某实体的行为数量
    long findEntityActionCount(String action, int entityType, int entityId);

    long findUserActionCount(String action, int userId, int entityType);

    //查询某人对某实体的行为状态
    int findEntityActionStatus(String action, int userId, int entityType, int entityId);

    //查询某个用户获得的行为数量
    int findEntityUserActionCount(String action, int entityUserId);

    List<Map<String, Object>> findEntityAction(String action, int entityType, int entityId);

    List<Map<String, Object>> findUserAction(String action, int userId, int entityType);
}
