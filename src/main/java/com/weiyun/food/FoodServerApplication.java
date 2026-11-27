package com.weiyun.food;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Food 社区服务端入口（现代栈重写版）。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class FoodServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodServerApplication.class, args);
    }
}
