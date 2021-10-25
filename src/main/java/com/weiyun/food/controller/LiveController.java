package com.weiyun.food.controller;


import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.LiveService;
import com.weiyun.food.service.impl.LiveServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@Api("直播")
@RestController
@RequestMapping("/live")
public class LiveController {

    @Autowired
    private LiveServiceImpl liveService;
    @ApiOperation("创建直播")
    @PostMapping("/createLive")
    public RespBean createLive(@RequestParam("liveName") String liveName){

        try {
           return liveService.createLive(liveName);
        } catch (IOException e) {
            e.printStackTrace();
            return RespBean.error("创建失败");
        }

    }


    @ApiOperation("删除")
    @PostMapping("/deleteLive")
    public RespBean deleteLive(@RequestParam("cid") String cid){

        try {
            return liveService.deleteLive(cid);
        } catch (IOException e) {
            e.printStackTrace();
            return RespBean.error("删除失败");
        }

    }


    @ApiOperation("创建直播")
    @PostMapping("/getLives")
    public RespBean createLive(){

        try {
            return liveService.getLives();
        } catch (IOException e) {
            e.printStackTrace();
            return RespBean.error("获取失败");
        }

    }
}
