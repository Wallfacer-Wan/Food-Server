package com.weiyun.food.config;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/24 - 17:59
 * @Version:v1.0
 */

import com.weiyun.food.pojo.User;
import org.springframework.stereotype.Component;

/**
 * 持有用户信息，用于代替session对象
 */
@Component
public class HostHolder {
    private ThreadLocal<User> users = new ThreadLocal<>();
    //写get/set方法
    public void setUser(User user){
        users.set(user);
    }
    public User getUser(){
        return users.get();
    }
    //清理
    public void clear(){
        users.remove();
    }
}

