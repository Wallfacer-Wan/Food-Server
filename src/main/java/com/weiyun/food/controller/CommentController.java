package com.weiyun.food.controller;

import com.weiyun.food.pojo.Comment;
import com.weiyun.food.pojo.CommentVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-10-23 17:21
 **/
@Controller
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    public RespBean addComment(@RequestBody Comment comment){
        commentService.addComment(comment);
        return RespBean.success(comment);
    }

    @PostMapping("/getPostComment/{id}")
    public RespBean getCommentByPostId(@PathVariable("id")int id){
        List<CommentVo> comments =  commentService.getCommentByPostId(id);
        return RespBean.success(comments);
    }
}
