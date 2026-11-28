package com.weiyun.food.comment.controller;

import com.weiyun.food.comment.dto.CommentCreateRequest;
import com.weiyun.food.comment.entity.Comment;
import com.weiyun.food.comment.service.CommentService;
import com.weiyun.food.common.response.RespBean;
import com.weiyun.food.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 评论接口。
 */
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public RespBean<Long> create(@Valid @RequestBody CommentCreateRequest request,
                                 @CurrentUser Long userId) {
        return RespBean.ok(commentService.create(request, userId));
    }

    @GetMapping("/post/{postId}")
    public RespBean<List<Comment>> byPost(@PathVariable long postId) {
        return RespBean.ok(commentService.listByPost(postId));
    }

    @DeleteMapping("/{id}")
    public RespBean<Void> delete(@PathVariable long id, @CurrentUser Long userId) {
        commentService.delete(id, userId);
        return RespBean.ok();
    }
}
