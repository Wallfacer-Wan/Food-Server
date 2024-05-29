package com.weiyun.food.controller;

import com.weiyun.food.config.HostHolder;
import com.weiyun.food.pojo.*;
import com.weiyun.food.service.ActionService;
import com.weiyun.food.service.FollowService;
import com.weiyun.food.service.LikeService;
import com.weiyun.food.service.UserService;
import com.weiyun.food.utils.MD5;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/user")
@CrossOrigin
@Api("用户操作")
@Slf4j
public class UserController {
    @Value("${server.servlet.context-path}")
    private String contextPath;
    @Autowired
    private HostHolder hostHolder;
    @Autowired
    private UserService userService;

    @Autowired
    private ActionService actionService;

    @PostMapping("/register")
    @ApiOperation("注册")
    public RespBean register(@RequestBody UserVo userVo) {
        try {
            User user = new User();
            userVo.setPassword(MD5.encrypt(userVo.getPassword()));
            BeanUtils.copyProperties(userVo, user);

            String username = userVo.getUsername();
            if (userService.selectByUsername(username) == null) {
                userService.register(user);
                return RespBean.success("注册成功");
            } else {
                return RespBean.error("用户已经存在");
            }
        } catch (IOException e) {
            return RespBean.error("注册失败");
        }
    }

    @PostMapping("/login")
    @ApiOperation("登录")
    public RespBean login(@RequestParam("username") String username, @RequestParam("password") String password, HttpServletResponse response) {

        Map<String, Object> map = userService.login(username, password, 3600 * 12);

        if (map.containsKey("ticket")) {
            Cookie cookie = new Cookie("ticket", (String) map.get("ticket"));
            cookie.setMaxAge(3600 * 12);
            cookie.setPath(contextPath);
            response.addCookie(cookie);
            return RespBean.success("登录成功", map.get("user"));
        } else {
            return RespBean.error((String) map.get("error"));
        }
    }

    @GetMapping("/logout")
    public RespBean logout(@CookieValue("ticket") String ticket) {
        userService.logout(ticket);
        return RespBean.success("退出成功");
    }

    @GetMapping("profile/{userId}")
    @ApiOperation("个人主页")
    public RespBean profile(@PathVariable("userId") int userId) {
        User user = userService.getById(userId);

        long followeeCount = actionService.findUserActionCount("follow", userId,0);
        long followerCount = actionService.findEntityActionCount("follow", 0,userId);
        int userLikeCount = actionService.findEntityUserActionCount("like",userId);

        //是否已关注
        int hasFollowed = 0;
        if (hostHolder.getUser() != null) {
            hasFollowed = actionService.findEntityActionStatus("follow",hostHolder.getUser().getId(), 0, userId);
        }

        HashMap<String, Object> map = new HashMap<>();
        map.put("user", user);
        map.put("followeeCount", followeeCount);
        map.put("followerCount", followerCount);
        map.put("userLikeCount", userLikeCount);
        map.put("hasFollowed", hasFollowed);
        return RespBean.success("profile", map);
    }
}
