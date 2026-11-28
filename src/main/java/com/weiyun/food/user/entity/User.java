package com.weiyun.food.user.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体。密码字段存储 BCrypt 哈希，永不出参。
 */
@Data
@TableName("user")
public class User implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String username;

    /** 密码哈希：任何 JSON 序列化路径都不得输出（缓存/接口统一防泄露）。 */
    @JsonIgnore
    private String password;

    private String nickname;

    private String image;

    private Integer fan;

    private Integer attention;

    private String token;

    private LocalDateTime createTime;
}
