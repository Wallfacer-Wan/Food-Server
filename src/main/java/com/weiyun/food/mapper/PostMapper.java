package com.weiyun.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.pojo.Post;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
public interface PostMapper extends BaseMapper<Post> {

    List<Post> selectByUserId(int id);

    List<Post> selectByType(int type);

    List<Post> selectAllBriefs();

    List<Post> selectByTitle(String title);
}
