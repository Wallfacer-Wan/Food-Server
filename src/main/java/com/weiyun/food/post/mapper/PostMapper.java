package com.weiyun.food.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.post.entity.Post;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜谱 Mapper。
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {
}
