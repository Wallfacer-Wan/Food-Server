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
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author jie
 * @since 2021-10-29
 */
@Controller
//@RequestMapping("/attention")
public class AttentionController {

    @Autowired
    private AttentionServiceImpl attentionService;

    @Autowired
    private UserServiceImpl userService;

    @ApiOperation("关注")
    @PostMapping("/add")
    public RespBean addAttention(@RequestParam("accid") Integer accid,@RequestParam("userId") Integer userId){
        Attention attention = new Attention();
        attention.setFanId(accid);
        attention.setAttentionId(userId);
        if(attentionService.save(attention)){
            return RespBean.success("关注成功");
        }else {
            return RespBean.error("关注失败");
        }
    }

    @ApiOperation("获取自己的粉丝")
    @GetMapping("getFans")
    public List<User> getFansById(@RequestParam("userId") Integer userId ){

        return userService.getFans(userId);
    }
}
