package com.weiyun.food.controller;


import com.weiyun.food.pojo.Post;
import com.weiyun.food.pojo.PostVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.MeasureService;
import com.weiyun.food.service.PostService;
import com.weiyun.food.service.impl.AliyunOSSServiceImpl;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
@RestController
@RequestMapping("/post")
public class PostController {


    @Autowired
    private PostService postService;



    @PostMapping("/postArticle")
    @ApiOperation("上传文章")
    public RespBean postArticle(@RequestBody PostVo postVo){
        return postService.postArticle(postVo);
    }

//    @GetMapping("/getArticle")
//    @ApiOperation("上传文章")
//    public RespBean postArticle(){
//    }

}
