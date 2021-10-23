package com.weiyun.food;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.weiyun.food")
public class Food2Application {

    public static void main(String[] args) {
        SpringApplication.run(Food2Application.class, args);
    }

}
