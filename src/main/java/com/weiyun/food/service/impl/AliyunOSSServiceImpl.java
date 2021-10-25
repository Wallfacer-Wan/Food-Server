package com.weiyun.food.service.impl;


import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.weiyun.food.config.AliyunConfig;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.AliyunOSSService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.UUID;


@Service
public class AliyunOSSServiceImpl {


    @Autowired
    private OSS ossClient;
    @Autowired
    private AliyunConfig aliyunConfig;



    public String upload(MultipartFile uploadFile) {

        // 获取oss的Bucket名称
        String bucketName = aliyunConfig.getBucketName();
        // 获取oss的地域节点
        String endpoint = aliyunConfig.getEndPoint();
        // 获取oss的AccessKeySecret
        String accessKeySecret = aliyunConfig.getAccessKeySecret();
        // 获取oss的AccessKeyId
        String accessKeyId = aliyunConfig.getAccessKeyId();
        String returnImgeUrl = "";
        //文件新路径
        String fileName = uploadFile.getOriginalFilename();
        String ext = fileName.substring(fileName.lastIndexOf("."));
        //1 在文件名称里面添加随机唯一的值
        String uuid = UUID.randomUUID().toString().replaceAll("-","");
        // yuy76t5rew01.jpg
        fileName = uuid+ext;

        // 上传到阿里云
        // 获取文件输入流
        InputStream inputStream = null;
        try {
            inputStream=uploadFile.getInputStream();
        } catch (Exception e) {
            e.printStackTrace();
        }
        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentType("image/jpg");
        ossClient.putObject(bucketName, fileName, inputStream,meta);
        returnImgeUrl = "http://" + bucketName + "." + endpoint + "/" + fileName;
        return returnImgeUrl;
    }


    public RespBean uploads(MultipartFile[] file) {

        // 获取oss的Bucket名称
        String bucketName = aliyunConfig.getBucketName();
        // 获取oss的地域节点
        String endpoint = aliyunConfig.getEndPoint();

        for (MultipartFile uploadFile : file) {
            String fileName = uploadFile.getOriginalFilename();
//            String filePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            String uploadImgeUrl ="seconds" + "/" + fileName;

            InputStream inputStream = null;
            try {
                inputStream=uploadFile.getInputStream();
            } catch (Exception e) {
                e.printStackTrace();
            }
            ObjectMetadata meta = new ObjectMetadata();
            meta.setContentType("image/jpg");
            ossClient.putObject(bucketName, uploadImgeUrl, inputStream,meta);
        }

        return RespBean.success("成功");
    }
}

