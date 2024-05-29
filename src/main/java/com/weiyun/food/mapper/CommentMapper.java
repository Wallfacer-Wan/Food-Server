package com.weiyun.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.pojo.Comment;
import com.weiyun.food.pojo.CommentVos;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {
    List<Comment> selectByPostId(int id);

    List<Comment> selectByParentId(Integer id);

    List<CommentVos> getMyComment(String userId);

    @Update("update comment set user_id=#{userId} ,username=#{username} where id = #{id}")
    void updateUser(@Param("userId") int userId, @Param("username") String username, @Param("id") int id);

}
