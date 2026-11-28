package com.weiyun.food;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.pojo.User;

import com.weiyun.food.utils.CheckSumBuilder;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/14 - 23:39
 * @Version:v1.0
 */
public class UserServiceImplTest {

    @Test
    public void testRegister() throws IOException {
        User user = new User();
        user.setUsername("pp12345pp");
        user.setPassword("pp12345pp");
        user.setNickname("John");
        register(user);
    }

    public RespBean register(User user) throws IOException {
        DefaultHttpClient httpClient = new DefaultHttpClient();
        String url = "https://api.netease.im/nimserver/user/create.action";
        HttpPost httpPost = new HttpPost(url);
        String appKey = "bf21a0c653374302af4cb5074e17a983";
        String appSecret = "52b942faf413";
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
//        baseMapper.insert(user);
        return RespBean.success("注册成功");
    }
}
