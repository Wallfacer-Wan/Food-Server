package com.weiyun.food.user.vo;

import lombok.Data;

/**
 * 登录成功返回：JWT token + 用户信息。
 */
@Data
public class LoginVO {

    private String token;
    private UserVO user;
}
