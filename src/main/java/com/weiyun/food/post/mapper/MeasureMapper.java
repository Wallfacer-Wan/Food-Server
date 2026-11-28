package com.weiyun.food.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.post.entity.Measure;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜谱步骤 Mapper。
 */
@Mapper
public interface MeasureMapper extends BaseMapper<Measure> {

    @Select("SELECT * FROM measure WHERE post_id = #{postId} ORDER BY number")
    List<Measure> selectByPostId(@Param("postId") Long postId);

    @Delete("DELETE FROM measure WHERE post_id = #{postId}")
    int deleteByPostId(@Param("postId") Long postId);
}
