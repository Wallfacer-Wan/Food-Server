package com.weiyun.food.controller;



import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/text")
//@RestController
public class TextController {

    @RequestMapping("/hello")
    public String hello(){
        return "hello";
    }
}
