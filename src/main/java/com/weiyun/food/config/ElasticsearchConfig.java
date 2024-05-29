package com.weiyun.food.config;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/22 - 8:38
 * @Version:v1.0
 */
@Configuration
//  @AutoConfigureBefore将会在Redis类加载前加载
//  由于Redis采用的是Yaml配置的方式，没有使用配置类方式，所以采用RedisAutoConfiguration
@AutoConfigureBefore(RedisAutoConfiguration.class)
public class ElasticsearchConfig {
    //  解决netty启动冲突问题
    //  see Netty4Utils.setAvailableProcessors()
    //  @PostConstruct在@Bean之前执行
    @PostConstruct
    void init() {
        System.setProperty("es.set.netty.runtime.available.processors", "false");
    }
}
