package com.weiyun.food.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weiyun.food.pojo.LoginTicket;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.pojo.User;
import org.apache.kafka.common.protocol.types.Field;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface UserService extends IService<User> {
  void register(User user) throws IOException;
  Map<String, Object> login(String username, String password, long expiredSeconds);
  void logout(String ticket);
  User selectByUsername(String username);
  LoginTicket findLoginTicket(String ticket);
  User findUserById(int id);
}

