package com.weiyun.food.service.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.JsonObject;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.LiveService;
import com.weiyun.food.utils.CheckSumBuilder;
import org.apache.http.HttpEntity;
import org.apache.http.entity.StringEntity;
import org.springframework.stereotype.Service;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.apache.http.Consts;

import java.io.IOException;
import java.util.Date;
@Service
public class LiveServiceImpl implements LiveService {
    @Override
    public RespBean createLive(String liveName) throws IOException {

        String url = "https://vcloud.163.com/app/channel/create";
        String appKey = "a5364e769695f9964eb02f3ca989630e";
        String appSecret = "104360151b8d";
        String nonce = "123456";
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        String checkSum = CheckSumBuilder.getCheckSum(appSecret, nonce, curTime);//参考 计算CheckSum的java代码

        DefaultHttpClient httpClient = new DefaultHttpClient();
        HttpPost httpPost = new HttpPost(url);

        // 设置请求的header
        httpPost.addHeader("AppKey", appKey);
        httpPost.addHeader("Nonce", nonce);
        httpPost.addHeader("CurTime", curTime);
        httpPost.addHeader("CheckSum", checkSum);
        httpPost.addHeader("Content-Type", "application/json;charset=utf-8");

        // 设置请求的参数
        JSONObject json = new JSONObject();
        json.put("name", liveName);
        json.put("type",1);
        StringEntity params = new StringEntity(String.valueOf(json), Consts.UTF_8);
        httpPost.setEntity(params);

        // 执行请求
        HttpResponse response = httpClient.execute(httpPost);
        String rJson = EntityUtils.toString(response.getEntity());
        // 打印执行结果
        System.out.println(rJson);

        return RespBean.success("创建成功", rJson);
    }

    @Override
    public RespBean deleteLive(String cid) throws IOException {
        String url = "https://vcloud.163.com/app/channel/delete";
        String appKey = "a5364e769695f9964eb02f3ca989630e";
        String appSecret = "104360151b8d";
        String nonce = "123456";
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        String checkSum = CheckSumBuilder.getCheckSum(appSecret, nonce, curTime);//参考 计算CheckSum的java代码

        DefaultHttpClient httpClient = new DefaultHttpClient();
        HttpPost httpPost = new HttpPost(url);

        // 设置请求的header
        httpPost.addHeader("AppKey", appKey);
        httpPost.addHeader("Nonce", nonce);
        httpPost.addHeader("CurTime", curTime);
        httpPost.addHeader("CheckSum", checkSum);
        httpPost.addHeader("Content-Type", "application/json;charset=utf-8");

        // 设置请求的参数
        JSONObject json = new JSONObject();
        json.put("cid", cid);
        StringEntity params = new StringEntity(String.valueOf(json), Consts.UTF_8);
        httpPost.setEntity(params);

        // 执行请求
        HttpResponse response = httpClient.execute(httpPost);

        // 打印执行结果
        System.out.println(EntityUtils.toString(response.getEntity(), "utf-8"));
        return RespBean.success("删除成功");
    }

    @Override
    public RespBean getLives() throws IOException {
        DefaultHttpClient httpClient = new DefaultHttpClient();
        String url = "https://vcloud.163.com/app/channellist";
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
        httpPost.addHeader("Content-Type", "application/json;charset=utf-8");
        StringEntity params = new StringEntity("{\"records\":8, \"pnum\":1, \"ofield\": \"ctime\", \"sort\": 0,\"status\": 1}", Consts.UTF_8);
        httpPost.setEntity(params);

        // 执行请求
        HttpResponse response = httpClient.execute(httpPost);
//        HttpEntity entity = response.getEntity();
//        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(entity));
//        // 打印执行结果
        String rjson = EntityUtils.toString(response.getEntity());
        System.out.println(rjson);
        Object s = JSON.parse(rjson);
        return RespBean.success("",s);
    }

    public RespBean getPull(String cid) throws IOException {

        String url = "https://vcloud.163.com/app/address";
        String appKey = "a5364e769695f9964eb02f3ca989630e";
        String appSecret = "104360151b8d";
        String nonce = "123456";
        String curTime = String.valueOf((new Date()).getTime() / 1000L);
        String checkSum = CheckSumBuilder.getCheckSum(appSecret, nonce, curTime);//参考 计算CheckSum的java代码

        DefaultHttpClient httpClient = new DefaultHttpClient();
        HttpPost httpPost = new HttpPost(url);

        // 设置请求的header
        httpPost.addHeader("AppKey", appKey);
        httpPost.addHeader("Nonce", nonce);
        httpPost.addHeader("CurTime", curTime);
        httpPost.addHeader("CheckSum", checkSum);
        httpPost.addHeader("Content-Type", "application/json;charset=utf-8");
        // 设置请求的参数
        JSONObject json = new JSONObject();
        json.put("cid", cid);
        StringEntity params = new StringEntity(String.valueOf(json), Consts.UTF_8);
        httpPost.setEntity(params);

        // 执行请求
        HttpResponse response = httpClient.execute(httpPost);
//        HttpEntity entity = response.getEntity();
//        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(entity));
//        // 打印执行结果
        String rjson = EntityUtils.toString(response.getEntity());
        System.out.println(rjson);
        Object s = JSON.parse(rjson);
        return RespBean.success("获取成功",s);
    }
}