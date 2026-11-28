package com.weiyun.food.post.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 菜谱实体（MySQL 侧）。ES 索引在搜索域单独定义，不与此耦合。
 */
@Data
@TableName("post")
public class Post implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;
    private String image;
    private Long userId;
    private String nickname;
    private String username;
    private String history;
    private String content;
    private String ingredient;
    private String nutrition;
    private Integer type;
    private Integer likes;
    private LocalDateTime createTime;
}
