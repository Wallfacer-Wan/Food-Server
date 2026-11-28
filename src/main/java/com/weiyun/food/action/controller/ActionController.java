package com.weiyun.food.action.controller;

import com.weiyun.food.action.service.ActionService;
import com.weiyun.food.common.response.RespBean;
import com.weiyun.food.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 行为接口：点赞/收藏/投币/分享/关注共用一套端点。
 */
@RestController
@RequestMapping("/api/actions")
@RequiredArgsConstructor
public class ActionController {

    private final ActionService actionService;

    /** 触发行为，返回操作后状态。 */
    @GetMapping("/{action}/{entityType}/{entityId}/{entityUserId}")
    public RespBean<Integer> action(@PathVariable String action,
                                    @PathVariable int entityType,
                                    @PathVariable long entityId,
                                    @PathVariable long entityUserId,
                                    @CurrentUser Long userId) {
        return RespBean.ok(actionService.toggle(action, userId, entityType, entityId, entityUserId));
    }

    /** 查询某实体（菜谱/直播/评论）的全部行为状态，entitiesUserId 对菜谱作者传作者ID。 */
    @GetMapping("/status/{entityType}/{entityId}/{entityUserId}")
    public RespBean<Map<String, Object>> status(@PathVariable int entityType,
                                                @PathVariable long entityId,
                                                @PathVariable long entityUserId,
                                                @CurrentUser Long userId) {
        return RespBean.ok(actionService.batchStatus(entityType, entityId, entityUserId, userId));
    }
}
