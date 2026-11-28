package com.weiyun.food.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户视图对象：对外输出，绝不含密码。
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String image;
    private Integer fan;
    private Integer attention;
    private LocalDateTime createTime;
}
