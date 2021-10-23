package com.weiyun.food.service;

import com.weiyun.food.pojo.Comment;
import com.weiyun.food.pojo.CommentVo;

import java.util.List;

public interface CommentService {
    void addComment(Comment comment);

    List<CommentVo> getCommentByPostId(int id);
}
