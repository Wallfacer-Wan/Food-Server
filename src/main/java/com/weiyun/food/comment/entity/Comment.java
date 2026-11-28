package com.weiyun.food.comment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论实体。parentId=0 表示顶层评论。
 */
@Data
@TableName("comment")
public class Comment implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String username;
    private String nickname;
    private Long postId;
    private String content;
    private Long parentId;
    private LocalDateTime createTime;
}
