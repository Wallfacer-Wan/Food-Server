package com.weiyun.food;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.weiyun.food.mapper")   //扫描到具体mapper目录，不然映射不了xml文件
public class Food2Application {

    public static void main(String[] args) throws Exception {
        SpringApplication.run(Food2Application.class, args);
    }

}
