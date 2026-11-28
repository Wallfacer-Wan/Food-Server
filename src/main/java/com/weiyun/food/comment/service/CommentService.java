package com.weiyun.food.comment.service;

import com.weiyun.food.comment.dto.CommentCreateRequest;
import com.weiyun.food.comment.entity.Comment;
import com.weiyun.food.comment.mapper.CommentMapper;
import com.weiyun.food.common.exception.BizException;
import com.weiyun.food.post.mapper.PostMapper;
import com.weiyun.food.user.entity.User;
import com.weiyun.food.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评论服务。
 */
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final AuthService authService;

    /** 发表评论：校验菜谱存在，作者信息从当前用户带入。 */
    public Long create(CommentCreateRequest request, long userId) {
        if (postMapper.selectById(request.getPostId()) == null) {
            throw new BizException(404, "菜谱不存在");
        }
        User user = authService.findUserById(userId);
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setUsername(user.getUsername());
        comment.setNickname(user.getNickname());
        comment.setPostId(request.getPostId());
        comment.setContent(request.getContent());
        comment.setParentId(request.getParentId() == null ? 0L : request.getParentId());
        commentMapper.insert(comment);
        return comment.getId();
    }

    /** 某菜谱下的评论。 */
    public List<Comment> listByPost(long postId) {
        return commentMapper.selectByPostId(postId);
    }

    /** 删除评论：仅作者可删。 */
    public void delete(long commentId, long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BizException(404, "评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BizException(403, "无权删除他人评论");
        }
        commentMapper.deleteById(commentId);
    }
}
