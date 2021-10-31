package com.weiyun.food.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.pojo.User;

import java.io.IOException;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author jie
 * @since 2021-10-20
 */
public interface UserService extends IService<User> {

  RespBean register(User user) throws IOException;
  User selectByUsername(String username);
  List<User> getFans(Integer id);
}
