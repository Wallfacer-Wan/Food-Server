package com.weiyun.food.user.controller;

import com.weiyun.food.common.response.RespBean;
import com.weiyun.food.security.CurrentUser;
import com.weiyun.food.user.dto.LoginRequest;
import com.weiyun.food.user.dto.RegisterRequest;
import com.weiyun.food.user.service.AuthService;
import com.weiyun.food.user.vo.LoginVO;
import com.weiyun.food.user.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口。注册/登录放行，其余需 JWT。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public RespBean<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return RespBean.ok();
    }

    @PostMapping("/login")
    public RespBean<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return RespBean.ok(authService.login(request));
    }

    @GetMapping("/me")
    public RespBean<UserVO> me(@CurrentUser Long userId) {
        return RespBean.ok(authService.getUserVO(userId));
    }

    @PostMapping("/logout")
    public RespBean<Void> logout(
            @org.springframework.web.bind.annotation.RequestHeader(value = "Authorization", required = false)
            String authorization) {
        String token = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7) : authorization;
        authService.logout(token);
        return RespBean.ok();
    }
}
