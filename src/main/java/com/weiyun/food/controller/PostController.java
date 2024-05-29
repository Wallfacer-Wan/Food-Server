package com.weiyun.food.controller;


import com.weiyun.food.config.HostHolder;
import com.weiyun.food.config.LoginRequired;
import com.weiyun.food.pojo.Post;
import com.weiyun.food.pojo.PostVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.ActionService;
import com.weiyun.food.service.PostService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
@RestController
@RequestMapping("/post")
@CrossOrigin
public class PostController {

    @Autowired
    private HostHolder hostHolder;

    @Autowired
    private PostService postService;

    @Autowired
    private ActionService actionService;

    @PostMapping("/postArticle")
    @ApiOperation("上传文章")
    public RespBean postArticle(@RequestBody PostVo postVo) {
        return postService.postArticle(postVo);
    }

    @LoginRequired
    @GetMapping("/getArticle/{id}")
    @ApiOperation("通过文章id获取文章")
    public RespBean getArticleById(@PathVariable("id") int id) {
        PostVo postVo = postService.getArticleById(id);
        actionService.action("click", hostHolder.getUser().getId(), 1, id, postVo.getPost().getUserId());
        return RespBean.success("postVo", postVo);
    }

    @GetMapping("/getBriefs/{userId}/{limit}")
    @ApiOperation("获取随机文章")
    public RespBean getBriefs(@PathVariable("userId") int userId, @PathVariable("limit") int limit) {
        List<Post> posts = postService.getBriefs(userId, limit);
        return RespBean.success("posts", posts);
    }

    @GetMapping("/recommend/{userId}")
    @ApiOperation("获取推荐文章")
    public RespBean recommend(@PathVariable("userId") int userId) {
        System.out.println("推荐食谱");
        List<Post> posts = postService.recommend(userId);
        return RespBean.success("posts", posts);
    }

    @GetMapping("/rank")
    @ApiOperation("获取食谱排行榜")
    public RespBean recommend() {
        System.out.println("食谱排行榜");
        List<Post> posts = postService.rank();
        return RespBean.success("posts", posts);
    }

    @GetMapping("/getUserArticle/{id}")
    @ApiOperation("通过用户id获取文章")
    public RespBean getArticleByUserId(@PathVariable("id") int id) {
        List<PostVo> postVos = postService.getArticleByUserId(id);
        return RespBean.success("postVos", postVos);
    }

    @GetMapping("/getTypeArticle/{type}")
    @ApiOperation("通过类型获取文章")
    public RespBean getArticleByType(@PathVariable("type") int type) {
        List<PostVo> postVos = postService.getArticleByType(type);
        return RespBean.success("postVos", postVos);
    }


    @GetMapping("/search/{title}")
    @ApiOperation("根据标题关键字搜索文章")
    public RespBean search(@PathVariable("title") String title) {
        List<Post> postVos = postService.search(title);
        return RespBean.success("postVos", postVos);
    }

    @GetMapping("/deleteArticle/{id}")
    @ApiOperation("根据id删除文章")
    public RespBean deleteArticle(@PathVariable("id") int id) {
        postService.deleteArticle(id);
        return RespBean.success("success");
    }

}
