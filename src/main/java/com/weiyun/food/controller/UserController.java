package com.weiyun.food.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.weiyun.food.pojo.LoginVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.pojo.User;
import com.weiyun.food.pojo.UserVo;
import com.weiyun.food.service.UserService;
import com.weiyun.food.service.impl.UserServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author jie
 * @since 2021-10-20
 */
@RestController
@RequestMapping("/user")
@Api("用户操作")
@Slf4j
public class UserController {
    @Autowired
    private UserServiceImpl userService;

    @PostMapping("/register")
    @ApiOperation("注册")
    public RespBean register(@RequestBody UserVo userVo) {
        try {
            System.out.println(userVo);
            String username = userVo.getUsername();
            List<User> users = userService.list(new QueryWrapper<User>().eq("username", username));
            User user = new User();
            BeanUtils.copyProperties(userVo,user);
            System.out.println(user);
            if(users.isEmpty()){
                return userService.register(user);
            }else {
                return RespBean.error("用户已经存在");
            }
        } catch (IOException e) {
           return RespBean.error("注册失败");
        }
    }

    @PostMapping("/login")
    @ApiOperation("登录")
    public RespBean login(@RequestParam("accid") String accid,@RequestParam("password") String password) {
        log.info(accid);

        List<User> users = null;
        try {
            users = userService.list(new QueryWrapper<User>().eq("username", accid));
        } catch (Exception e) {
            return RespBean.error("用户不存在");
        }
        if(!users.isEmpty()){
            if((users.get(0).getPassword()).equals(password)){
                users.get(0).setPassword(null);
                return RespBean.success("登录成功",users.get(0));
            }else {
                return RespBean.error("密码错误");
            }
        }
        return RespBean.error("用户名不存在");
    }
}
