package com.weiyun.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.pojo.Comment;
import com.weiyun.food.pojo.CommentVos;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {
    List<Comment> selectByPostId(int id);

    List<Comment> selectByParentId(Integer id);

    CommentVos getMyComment(String userId);
}
