package com.weiyun.food.attention.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.attention.entity.Attention;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 关注关系 Mapper。
 */
@Mapper
public interface AttentionMapper extends BaseMapper<Attention> {

    @Select("SELECT * FROM attention WHERE fan_id = #{fanId}")
    List<Attention> selectByFanId(@Param("fanId") Long fanId);

    @Select("SELECT * FROM attention WHERE attention_id = #{attentionId}")
    List<Attention> selectByAttentionId(@Param("attentionId") Long attentionId);
}
