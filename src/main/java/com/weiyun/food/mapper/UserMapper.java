package com.weiyun.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.pojo.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author jie
 * @since 2021-10-20
 */
public interface UserMapper extends BaseMapper<User> {

    User selectByUsername(String username);

    List<User> selectFanUser(@Param("id") int id);

    List<User> selectAttentionUser(@Param("id") int id);

}
