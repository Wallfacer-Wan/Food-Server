package com.weiyun.food.controller;

import com.weiyun.food.pojo.Comment;
import com.weiyun.food.pojo.CommentVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.CommentService;
import com.weiyun.food.service.impl.CommentServiceImpl;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-10-23 17:21
 **/
@RestController
@RequestMapping("/comment")
@CrossOrigin
public class CommentController {

    @Autowired
    private CommentServiceImpl commentService;

    @PostMapping("/add")
    public RespBean addComment(@ApiParam(value = "parentId为被评论的评论id 直接评论文章不用填")
                                   @RequestBody Comment comment){
        comment.setCreateTime(new Date());
        commentService.addComment(comment);
        return RespBean.success("comment",comment);
    }

    @GetMapping("/getPostComment/{id}")
    public RespBean getCommentByPostId(@PathVariable("id")int id){
        List<CommentVo> comments =  commentService.getCommentByPostId(id);
        return RespBean.success("comments",comments);
    }

    @GetMapping("/getMyComment/{userId}" )
    @ApiOperation("获取别人给自己的评论")
    public RespBean getMyComment(@PathVariable("userId") String userId){
        System.out.println("myComment");
        return commentService.getMyComment(userId);
    }
}
