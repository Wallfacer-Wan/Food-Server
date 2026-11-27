package com.weiyun.food.service;

import com.weiyun.food.pojo.Comment;
import com.weiyun.food.pojo.CommentVo;
import com.weiyun.food.pojo.RespBean;

import java.util.List;

public interface CommentService {
    void addComment(Comment comment);

    List<CommentVo> getCommentByPostId(int id);


    RespBean getMyComment(String userId);
}
