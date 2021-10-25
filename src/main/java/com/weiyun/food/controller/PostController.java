package com.weiyun.food.controller;


import com.alibaba.fastjson.JSONObject;
import com.weiyun.food.config.RedisClient;
import com.weiyun.food.pojo.Post;
import com.weiyun.food.pojo.PostVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.PostService;
import com.weiyun.food.service.impl.PostServiceImpl;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    private PostServiceImpl postService;
    @Autowired
    private RedisClient redisClient;
    private String PREFIX = "article:";


    @PostMapping("/postArticle")
    @ApiOperation("上传文章")
    public RespBean postArticle(@RequestBody PostVo postVo){
        return postService.postArticle(postVo);
    }

    @GetMapping("/getArticle/{id}")
    @ApiOperation("通过文章id获取文章")
    public RespBean getArticleById(@PathVariable("id")int id){
        PostVo postVo = postService.getArticleById(id);
        return RespBean.success("postVo",postVo);
    }

    @GetMapping("/getBriefs")
    @ApiOperation("通过首页文章")
    public RespBean getBriefs(){
        List<Post> posts = postService.getBriefs();
        return RespBean.success("posts",posts);
    }

    @GetMapping("/getUserArticle/{id}")
    @ApiOperation("通过用户id获取文章")
    public RespBean getArticleByUserId(@PathVariable("id")int id){
        String string = redisClient.getString(PREFIX + id);
        if (!StringUtils.isBlank(string)) {
            return RespBean.success(string);
        }else {
            List<PostVo> postVos = postService.getArticleByUserId(id);
            redisClient.setString(PREFIX+id, JSONObject.toJSONString(postVos),60*60l);
            return RespBean.success("postVos", postVos);
        }
    }

    @GetMapping("/getTypeArticle/{type}")
    @ApiOperation("通过类型获取文章")
    public RespBean getArticleByType(@PathVariable("type")int type){
        List<PostVo> postVos = postService.getArticleByType(type);
        return RespBean.success("postVos",postVos);
    }


    @GetMapping("/search/{title}")
    @ApiOperation("根据标题关键字搜索文章")
    public RespBean search(@PathVariable("title")String title){
        List<Post> postVos = postService.search(title);
        return RespBean.success("postVos",postVos);
    }

}
