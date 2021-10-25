package com.weiyun.food.controller;


import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.impl.AliyunOSSServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@Api("oss上传、下载、删除")
@RequestMapping("/oss")
public class OssFileController {

    @Autowired
    private AliyunOSSServiceImpl ossService;


    @ApiOperation(value = "封面，步骤图片上传")
    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) {

           return ossService.upload(file);

        }


    @ApiOperation(value = "多文件上传")
//    @PostMapping("/uploads")
    public RespBean uploads(@RequestParam("file") MultipartFile[] file) {
        return ossService.uploads(file);
    }
}

