package com.weiyun.food.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weiyun.food.config.RedisKeyUtil;
import com.weiyun.food.mapper.UserMapper;
import com.weiyun.food.pojo.LoginTicket;
import com.weiyun.food.pojo.User;
import com.weiyun.food.service.UserService;
import com.weiyun.food.utils.CheckSumBuilder;
import com.weiyun.food.utils.MD5;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public void register(User user) throws IOException {
//        String url = "https://api.netease.im/nimserver/user/create.action";
//        String appKey = "bf21a0c653374302af4cb5074e17a983";
//        String appSecret = "52b942faf413";
//        String nonce = "123456";
//        String curTime = String.valueOf((new Date()).getTime() / 1000L);
//        String checkSum = CheckSumBuilder.getCheckSum(appSecret, nonce, curTime);//参考 计算CheckSum的java代码
//
//        // 设置url
//        DefaultHttpClient httpClient = new DefaultHttpClient();
//        HttpPost httpPost = new HttpPost(url);
//
//        // 设置请求的header
//        httpPost.addHeader("AppKey", appKey);
//        httpPost.addHeader("Nonce", nonce);
//        httpPost.addHeader("CurTime", curTime);
//        httpPost.addHeader("CheckSum", checkSum);
//        httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
//
//        // 设置请求的参数
//        List<NameValuePair> nvps = new ArrayList<NameValuePair>();
//        String username = user.getUsername();
//        nvps.add(new BasicNameValuePair("accid", username));
//        httpPost.setEntity(new UrlEncodedFormEntity(nvps, "utf-8"));

        // 执行请求
//        HttpResponse response = httpClient.execute(httpPost);
//        String json2 = EntityUtils.toString(response.getEntity());
//        JSONObject info = (JSONObject) JSON.parseObject(json2).get("info");
//        String token = info.getString("token");

        // 存入数据库
//        user.setToken(token);
        user.setCreateTime(new Date());
        user.setId(0);
        user.setFan(0);
        user.setAttention(0);
        baseMapper.insert(user);
    }

    @Override
    public Map<String, Object> login(String username, String password, long expiredSeconds) {
        Map<String, Object> map = new HashMap<>();
        //空值处理
        if (StringUtils.isBlank(username)) {
            map.put("error", "账号不能为空!");
            return map;
        }
        if (StringUtils.isBlank(password)) {
            map.put("error", "密码不能为空!");
            return map;
        }

        // 验证账号
        User user = baseMapper.selectByUsername(username);
        if (user == null) {
            map.put("error", "该账号不存在!");
            return map;
        }

        //验证密码
        password = MD5.encrypt(password);
        if (!password.equals(user.getPassword())){
            map.put("error", "密码不正确!");
            return map;
        }

        //生成登录凭证
        LoginTicket loginTicket = new LoginTicket();
        loginTicket.setUserId(user.getId());
        loginTicket.setTicket(UUID.randomUUID().toString());
        loginTicket.setStatus(0);
        loginTicket.setExpired(new Date(System.currentTimeMillis()+ expiredSeconds * 1000));

        // 存入redis
        String ticketKey = RedisKeyUtil.getTicketKey(loginTicket.getTicket());
        redisTemplate.opsForValue().set(ticketKey, loginTicket);

        //将生成的ticket值放在map集合中返回，也就是最终要传给客户端的一个cookie
        map.put("ticket", loginTicket.getTicket());
        user.setPassword(null);
        map.put("user", user);

        return map;
    }

    @Override
    public void logout(String ticket) {
        String ticketKey = RedisKeyUtil.getTicketKey(ticket);
        LoginTicket loginTicket = (LoginTicket) redisTemplate.opsForValue().get(ticketKey);
        loginTicket.setStatus(1);
        redisTemplate.opsForValue().set(ticketKey, loginTicket);
    }

    @Override
    public User selectByUsername(String username) {
        return baseMapper.selectByUsername(username);
    }

    @Override
    public LoginTicket findLoginTicket(String ticket) {
        String redisKey = RedisKeyUtil.getTicketKey(ticket);
        return (LoginTicket) redisTemplate.opsForValue().get(redisKey);
    }

    public User findUserById(int id) {
//        return userMapper.selectById(id);
        User user = getCache(id);
        if (user == null) {
            user = initCache(id);
        }
        return user;
    }

    // 1.优先从缓存中取值
    private User getCache(int userId) {
        String redisKey = RedisKeyUtil.getUserKey(userId);
        return (User) redisTemplate.opsForValue().get(redisKey);
    }

    // 2.取不到，初始化缓存数据
    private User initCache(int userId) {
        String redisKey = RedisKeyUtil.getUserKey(userId);
        User user = baseMapper.selectById(userId);
        redisTemplate.opsForValue().set(redisKey, user, 3600, TimeUnit.SECONDS);
        return user;
    }

    // 3.数据变更，清除缓存数据
    private void clearCache(int userId) {
        String redisKey = RedisKeyUtil.getUserKey(userId);
        redisTemplate.delete(redisKey);
    }

}
