package com.weiyun.food.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评论 Mapper。
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT * FROM comment WHERE post_id = #{postId} ORDER BY create_time DESC")
    List<Comment> selectByPostId(@Param("postId") Long postId);

    @Select("SELECT * FROM comment WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Comment> selectByUserId(@Param("userId") Long userId);
}
