package com.weiyun.food.service;

import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.pojo.User;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author jie
 * @since 2021-10-20
 */
public interface UserService extends IService<User> {

 public RespBean register(User user) throws IOException;
}
