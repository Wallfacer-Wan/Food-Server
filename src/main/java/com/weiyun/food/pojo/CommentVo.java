package com.weiyun.food.pojo;

import lombok.Data;

import java.util.List;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-10-23 17:39
 **/
@Data
public class CommentVo {
    private Comment parentComment;
    private List<Comment> childComment;

    public CommentVo(Comment parentComment, List<Comment> childComment) {
        this.parentComment = parentComment;
        this.childComment = childComment;
    }
}
