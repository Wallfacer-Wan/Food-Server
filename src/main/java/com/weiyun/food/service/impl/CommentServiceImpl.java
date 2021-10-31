package com.weiyun.food.service.impl;

import com.weiyun.food.mapper.CommentMapper;
import com.weiyun.food.pojo.Comment;
import com.weiyun.food.pojo.CommentVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-10-23 17:25
 **/
@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentMapper commentMapper;

    @Override
    public void addComment(Comment comment) {
        commentMapper.insert(comment);
    }

    public List<CommentVo> getCommentByPostId(int postId){
        List<Comment> comments = commentMapper.selectByPostId(postId);
       return comments.stream().map(comment -> {
            List<Comment> childComment = commentMapper.selectByParentId(comment.getId());
            return new CommentVo(comment,childComment);
        }).collect(Collectors.toList());
    }

    @Override
    public RespBean getMyComment(String userId) {
        return RespBean.success( "获取成功",commentMapper.getMyComment(userId)) ;
    }

}
