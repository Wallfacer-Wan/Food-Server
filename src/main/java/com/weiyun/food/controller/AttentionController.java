package com.weiyun.food.controller;


import com.weiyun.food.pojo.Attention;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.pojo.User;
import com.weiyun.food.service.AttentionService;
import com.weiyun.food.service.UserService;
import com.weiyun.food.service.impl.AttentionServiceImpl;
import com.weiyun.food.service.impl.UserServiceImpl;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author jie
 * @since 2021-10-29
 */
@RestController
@RequestMapping("/attention")
@CrossOrigin
public class AttentionController {

    @Autowired
    private AttentionServiceImpl attentionService;

    @Autowired
    private UserServiceImpl userService;

    @ApiOperation("关注")
    @PostMapping("/add")
    public RespBean addAttention(@RequestParam("fanId") Integer accid,@RequestParam("attentionId") Integer attentionId){
        Attention attention = new Attention();
        attention.setFanId(accid);
        attention.setAttentionId(attentionId);
        if(attentionService.save(attention)){
            return RespBean.success("关注成功");
        }else {
            return RespBean.error("关注失败");
        }
    }

    @ApiOperation("获取自己的粉丝")
    @GetMapping("/getFans/{userId}")
    public RespBean getFansById(@PathVariable("userId") Integer userId ){
        List<User> fans = attentionService.getFans(userId);
        return RespBean.success("fan",fans);
    }

    @ApiOperation("获取我关注的人")
    @GetMapping("/getAttentions/{userId}")
    public RespBean getAttentionById(@PathVariable("userId") Integer userId ){
        List<User> attention = attentionService.getAttentions(userId);
        return RespBean.success("attention",attention);
    }

}
