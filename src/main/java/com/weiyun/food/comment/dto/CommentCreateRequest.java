package com.weiyun.food.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发表评论请求。
 */
@Data
public class CommentCreateRequest {

    @NotNull(message = "菜谱ID不能为空")
    private Long postId;

    @NotBlank(message = "评论内容不能为空")
    private String content;

    /** 父评论ID，顶层传 0 或不传。 */
    private Long parentId;
}
