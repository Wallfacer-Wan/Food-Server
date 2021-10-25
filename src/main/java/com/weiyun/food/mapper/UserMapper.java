package com.weiyun.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.pojo.User;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author jie
 * @since 2021-10-20
 */
public interface UserMapper extends BaseMapper<User> {

    User selectByUsername(String username);
}
