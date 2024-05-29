package com.weiyun.food.controller;

import com.weiyun.food.config.HostHolder;
import com.weiyun.food.config.LoginRequired;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.FollowService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 15:51
 * @Version:v1.0
 */
@RestController
@RequestMapping("/follow")
@CrossOrigin
public class FollowController {
    @Autowired
    private HostHolder hostHolder;
    @Autowired
    private FollowService followService;

    @LoginRequired
    @GetMapping("/follow/{entityType}/{entityId}")
    @ApiOperation("关注")
    public RespBean follow(@PathVariable("entityType") int entityType, @PathVariable("entityId") int entityId) {
        followService.follow(hostHolder.getUser().getId(), entityType, entityId);
        return RespBean.success("已关注");
    }

    @LoginRequired
    @GetMapping("/unfollow/{entityType}/{entityId}")
    @ApiOperation("已取消关注")
    public RespBean unfollow(@PathVariable("entityType") int entityType, @PathVariable("entityId") int entityId) {
        followService.unfollow(hostHolder.getUser().getId(), entityType, entityId);
        return RespBean.success("已取消关注");
    }

    @LoginRequired
    @GetMapping("/followees/{offset}/{limit}")
    @ApiOperation("获取关注列表")
    public RespBean getFollowees(@PathVariable("offset") int offset, @PathVariable("limit") int limit) {
        List<Map<String, Object>> followees = followService.findFollowees(hostHolder.getUser().getId(), offset, limit);
        return RespBean.success("关注列表",followees);
    }

    @LoginRequired
    @GetMapping("/followers/{offset}/{limit}")
    @ApiOperation("获取粉丝列表")
    public RespBean getFollowers(@PathVariable("offset") int offset, @PathVariable("limit") int limit) {
        List<Map<String, Object>> followers = followService.findFollowers(hostHolder.getUser().getId(), offset, limit);
        return RespBean.success("粉丝列表",followers);
    }

}
