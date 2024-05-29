package com.weiyun.food.service.impl;

import com.weiyun.food.recommend.ItemCFDriver;
import com.weiyun.food.recommend.util.RedisDataExporterUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2024/5/26 - 0:21
 * @Version:v1.0
 */
@Slf4j
@Component
public class ScheduledServiceImpl {
    @Autowired
    private RedisDataExporterUtil redisDataExporterUtil;


//    @Scheduled(cron = "0/5 * * * * *")
//    public void scheduled() throws Exception {
//
//    }

//    @Scheduled(fixedRate = 5000)
//    public void scheduled1() {
//
//    }

    @Scheduled(fixedDelay = 5000)
    public void scheduled2() throws Exception {
        System.out.println("120000ms=====>>>>>fixedDelay{推荐算法}" + System.currentTimeMillis());
        redisDataExporterUtil.exportDataToFile();
        ItemCFDriver.Recommend();
    }

}