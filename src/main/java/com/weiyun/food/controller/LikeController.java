package com.weiyun.food.controller;

import com.weiyun.food.config.HostHolder;
import com.weiyun.food.config.LoginRequired;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.LikeService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/23 - 10:12
 * @Version:v1.0
 */
@RestController
@RequestMapping("/like")
@CrossOrigin
public class LikeController {
    @Autowired
    private HostHolder hostHolder;
    @Autowired
    private LikeService likeService;

    @LoginRequired
    @GetMapping("/{entityType}/{entityId}/{entityUserId}")
    @ApiOperation("点赞")
    public RespBean like(@PathVariable("entityType") int entityType,@PathVariable("entityId") int entityId, @PathVariable("entityUserId")int entityUserId) {
        Integer userId = hostHolder.getUser().getId();
        likeService.like(userId,entityType,entityId,entityUserId);
        long entityLikeCount = likeService.findEntityLikeCount(entityType, entityId);
        int entityLikeStatus = likeService.findEntityLikeStatus(userId, entityType, entityId);
        HashMap<String, Object> map = new HashMap<>();
        map.put("entityLikeCount", entityLikeCount);
        map.put("entityLikeStatus", entityLikeStatus);
        return RespBean.success("entityLike", map);
    }

}
