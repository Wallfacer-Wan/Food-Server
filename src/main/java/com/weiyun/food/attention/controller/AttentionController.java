package com.weiyun.food.attention.controller;

import com.weiyun.food.attention.service.AttentionService;
import com.weiyun.food.common.response.RespBean;
import com.weiyun.food.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 关注接口。
 */
@RestController
@RequestMapping("/api/attention")
@RequiredArgsConstructor
public class AttentionController {

    private final AttentionService attentionService;

    @PostMapping("/{attentionId}")
    public RespBean<Integer> toggle(@PathVariable long attentionId, @CurrentUser Long fanId) {
        return RespBean.ok(attentionService.toggle(fanId, attentionId));
    }

    @GetMapping("/following")
    public RespBean<List<Long>> following(@CurrentUser Long userId) {
        return RespBean.ok(attentionService.followingIds(userId));
    }

    @GetMapping("/followers")
    public RespBean<List<Long>> followers(@CurrentUser Long userId) {
        return RespBean.ok(attentionService.followerIds(userId));
    }

    @GetMapping("/status/{attentionId}")
    public RespBean<Boolean> status(@PathVariable long attentionId, @CurrentUser Long fanId) {
        return RespBean.ok(attentionService.isFollowing(fanId, attentionId));
    }
}
