package com.weiyun.food.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weiyun.food.mapper.UserMapper;
import com.weiyun.food.pojo.Attention;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.pojo.User;
import com.weiyun.food.service.AttentionService;
import com.weiyun.food.service.UserService;
import com.weiyun.food.utils.CheckSumBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author jie
 * @since 2021-10-20
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private AttentionService attentionService;
    @Override
    public RespBean register(User user) throws IOException {
        DefaultHttpClient httpClient = new DefaultHttpClient();
        String url = "https://api.netease.im/nimserver/user/create.action";
        HttpPost httpPost = new HttpPost(url);
        String appKey = "a5364e769695f9964eb02f3ca989630e";
        String appSecret = "104360151b8d";
        String nonce = "123456";
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        String checkSum = CheckSumBuilder.getCheckSum(appSecret, nonce, curTime);//参考 计算CheckSum的java代码

        // 设置请求的header
        httpPost.addHeader("AppKey", appKey);
        httpPost.addHeader("Nonce", nonce);
        httpPost.addHeader("CurTime", curTime);
        httpPost.addHeader("CheckSum", checkSum);
        httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");

        // 设置请求的参数
        List<NameValuePair> nvps = new ArrayList<NameValuePair>();
        System.out.println(user);
        String username = user.getUsername();
        nvps.add(new BasicNameValuePair("accid", username));
        httpPost.setEntity(new UrlEncodedFormEntity(nvps, "utf-8"));
        // 执行请求
        HttpResponse response = httpClient.execute(httpPost);
        String json2 = EntityUtils.toString(response.getEntity());
        System.out.println(json2);
        JSONObject info = (JSONObject) JSON.parseObject(json2).get("info");
        System.out.println(info.getString("token"));
        String token = info.getString("token");
        user.setToken(token);
        user.setCreateTime(new Date());
        user.setId(0);
        user.setFan(0);
        user.setAttention(0);
        userMapper.insert(user);
        return RespBean.success("注册成功");
    }

    @Override
    public User selectByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public List<User> getFans(Integer id) {
        ArrayList<Integer> ids = new ArrayList<>();
        List<Attention> attention_id = attentionService.list(new QueryWrapper<Attention>().eq("attention_id", id));
        for (Attention attention : attention_id) {
            ids.add(attention.getAttentionId());
        }
        List<User> users = userMapper.selectBatchIds(ids);
        return users;
    }
}
