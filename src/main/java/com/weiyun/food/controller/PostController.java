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

import java.util.List;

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

    @GetMapping("/getArticle/{id}")
    @ApiOperation("通过文章id获取文章")
    public RespBean getArticleById(@PathVariable("id")int id){
        PostVo postVo = postService.getArticleById(id);
        return RespBean.success(postVo);
    }

    @GetMapping("/getUserArticle/{id}")
    @ApiOperation("通过用户id获取文章")
    public RespBean getArticleByUserId(@PathVariable("id")int id){
        List<PostVo> postVos = postService.getArticleByUserId(id);
        return RespBean.success(postVos);
    }

    @GetMapping("/getTypeArticle/{type}")
    @ApiOperation("通过用户id获取文章")
    public RespBean getArticleByType(@PathVariable("type")int type){
        List<PostVo> postVos = postService.getArticleByType(type);
        return RespBean.success(postVos);
    }

}
