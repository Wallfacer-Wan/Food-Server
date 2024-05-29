package com.weiyun.food.controller;

import com.weiyun.food.config.HostHolder;
import com.weiyun.food.config.LoginRequired;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.ActionService;
import com.weiyun.food.service.LikeService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 10:12
 * @Version:v1.0
 */
@RestController
@RequestMapping("/action")
@CrossOrigin
public class ActionController {
    @Autowired
    private HostHolder hostHolder;
    @Autowired
    private ActionService actionService;

    @LoginRequired
    @GetMapping("/{action}/{entityType}/{entityId}/{entityUserId}")
    @ApiOperation("行为")
    public RespBean action(@PathVariable("action") String action, @PathVariable("entityType") int entityType, @PathVariable("entityId") int entityId, @PathVariable("entityUserId") int entityUserId) {
        Integer userId = hostHolder.getUser().getId();
        System.out.println(action);
        actionService.action(action, userId, entityType, entityId, entityUserId);
        long entityActionCount = actionService.findEntityActionCount(action, entityType, entityId);
        int entityActionStatus = actionService.findEntityActionStatus(action, userId, entityType, entityId);
        HashMap<String, Object> map = new HashMap<>();
        map.put("entityActionCount", entityActionCount);
        map.put("entityActionStatus", entityActionStatus);
        System.out.println(entityActionCount);
        return RespBean.success(action, map);
    }

    @LoginRequired
    @GetMapping("/status/{entityType}/{entityId}/{entityUserId}")
    @ApiOperation("行为状态")
    public RespBean actionStatus(@PathVariable("entityType") int entityType, @PathVariable("entityId") int entityId, @PathVariable("entityUserId") int entityUserId) {
        Integer userId = hostHolder.getUser().getId();

        long likeCount = actionService.findEntityActionCount("like", entityType, entityId);
        int likeStatus = actionService.findEntityActionStatus("like", userId, entityType, entityId);

        long collectCount = actionService.findEntityActionCount("collect", entityType, entityId);
        int collectStatus = actionService.findEntityActionStatus("collect", userId, entityType, entityId);

        long coinCount = actionService.findEntityActionCount("coin", entityType, entityId);
        int coinStatus = actionService.findEntityActionStatus("coin", userId, entityType, entityId);

        long shareCount = actionService.findEntityActionCount("share", entityType, entityId);
        int shareStatus = actionService.findEntityActionStatus("share", userId, entityType, entityId);

        long followCount = actionService.findEntityActionCount("follow", 0, entityUserId);
        int followStatus = actionService.findEntityActionStatus("follow", userId, 0, entityUserId);

        HashMap<String, Object> map = new HashMap<>();
        map.put("likeCount", likeCount);
        map.put("likeStatus", likeStatus);

        map.put("collectCount", collectCount);
        map.put("collectStatus", collectStatus);

        map.put("coinCount", coinCount);
        map.put("coinStatus", coinStatus);

        map.put("shareCount", shareCount);
        map.put("shareStatus", shareStatus);

        map.put("followCount", followCount);
        map.put("followStatus", followStatus);
        return RespBean.success("actionStatus", map);
    }

    @LoginRequired
    @GetMapping("/user/{action}/{userId}/{entityType}")
    @ApiOperation("获取行为列表")
    public RespBean userActionList(@PathVariable("action") String action, @PathVariable("userId") int userId, @PathVariable("entityType") int entityType) {
        List<Map<String, Object>> userAction = actionService.findUserAction(action, userId, entityType);
        return RespBean.success(action, userAction);
    }

    @LoginRequired
    @GetMapping("/entity/{action}/{entityType}/{entityId}")
    @ApiOperation("获取被行为列表")
    public RespBean entityActionList(@PathVariable("action") String action, @PathVariable("entityType") int entityType,@PathVariable("entityId") int entityId) {
        List<Map<String, Object>> entityAction = actionService.findEntityAction(action, entityType, entityId);
        return RespBean.success(action, entityAction);
    }

}
