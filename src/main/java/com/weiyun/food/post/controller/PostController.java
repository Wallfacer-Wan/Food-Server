package com.weiyun.food.post.controller;

import com.weiyun.food.common.page.PageResult;
import com.weiyun.food.common.response.RespBean;
import com.weiyun.food.post.dto.PostCreateRequest;
import com.weiyun.food.post.entity.Post;
import com.weiyun.food.post.service.PostService;
import com.weiyun.food.post.vo.PostVO;
import com.weiyun.food.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 菜谱接口。
 */
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public RespBean<Long> create(@Valid @RequestBody PostCreateRequest request,
                                 @CurrentUser Long userId) {
        return RespBean.ok(postService.create(request, userId));
    }

    @GetMapping("/{id}")
    public RespBean<PostVO> detail(@PathVariable long id) {
        return RespBean.ok(postService.getById(id));
    }

    @GetMapping
    public RespBean<PageResult<Post>> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return RespBean.ok(postService.list(current, size));
    }

    @GetMapping("/user/{userId}")
    public RespBean<PageResult<Post>> byUser(@PathVariable long userId,
                                             @RequestParam(defaultValue = "1") int current,
                                             @RequestParam(defaultValue = "10") int size) {
        return RespBean.ok(postService.listByUser(userId, current, size));
    }

    @GetMapping("/type/{type}")
    public RespBean<PageResult<Post>> byType(@PathVariable int type,
                                             @RequestParam(defaultValue = "1") int current,
                                             @RequestParam(defaultValue = "10") int size) {
        return RespBean.ok(postService.listByType(type, current, size));
    }

    @DeleteMapping("/{id}")
    public RespBean<Void> delete(@PathVariable long id, @CurrentUser Long userId) {
        postService.delete(id, userId);
        return RespBean.ok();
    }
}
