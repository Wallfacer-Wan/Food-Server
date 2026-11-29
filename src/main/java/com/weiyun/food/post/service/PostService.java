package com.weiyun.food.post.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weiyun.food.common.exception.BizException;
import com.weiyun.food.common.page.PageResult;
import com.weiyun.food.post.dto.IngredientDTO;
import com.weiyun.food.post.dto.MeasureDTO;
import com.weiyun.food.post.dto.PostCreateRequest;
import com.weiyun.food.post.entity.Measure;
import com.weiyun.food.post.entity.Post;
import com.weiyun.food.post.mapper.MeasureMapper;
import com.weiyun.food.post.mapper.PostMapper;
import com.weiyun.food.post.vo.PostVO;
import com.weiyun.food.search.service.PostIndexService;
import com.weiyun.food.user.entity.User;
import com.weiyun.food.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

/**
 * 菜谱服务：发帖、详情、分页列表、按用户/类型、删除。
 */
@Service
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;
    private final MeasureMapper measureMapper;
    private final AuthService authService;
    private final ObjectMapper objectMapper;
    private final PostIndexService postIndexService;

    /** 发帖：食材 JSON 入库，步骤逐条入库，作者信息从当前用户带入。 */
    @Transactional(rollbackFor = Exception.class)
    public Long create(PostCreateRequest request, long userId) {
        User author = authService.findUserById(userId);
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setImage(request.getImage());
        post.setUserId(userId);
        post.setNickname(author.getNickname());
        post.setUsername(author.getUsername());
        post.setHistory(request.getHistory());
        post.setContent(request.getContent());
        post.setNutrition(request.getNutrition());
        post.setType(request.getType());
        post.setLikes(0);
        post.setIngredient(toJson(request.getIngredients()));
        postMapper.insert(post);

        Long postId = post.getId();
        if (request.getMeasures() != null) {
            int order = 1;
            for (MeasureDTO dto : request.getMeasures()) {
                Measure m = new Measure();
                m.setPostId(postId);
                m.setNumber(dto.getNumber() == null ? order++ : dto.getNumber());
                m.setContent(dto.getContent());
                m.setPicture(dto.getPicture());
                measureMapper.insert(m);
            }
        }
        // 双写 ES 索引（容错，失败不影响发帖主流程）
        postIndexService.upsert(post);
        return postId;
    }

    /** 详情：解析食材 JSON + 载入步骤。 */
    public PostVO getById(long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BizException(404, "菜谱不存在");
        }
        return assemble(post);
    }

    /** 分页列表（最新在前）。 */
    public PageResult<Post> list(int current, int size) {
        Page<Post> page = postMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<Post>().orderByDesc(Post::getId));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 按用户分页。 */
    public PageResult<Post> listByUser(long userId, int current, int size) {
        Page<Post> page = postMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<Post>().eq(Post::getUserId, userId).orderByDesc(Post::getId));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 按类型分页。 */
    public PageResult<Post> listByType(int type, int current, int size) {
        Page<Post> page = postMapper.selectPage(new Page<>(current, size),
                new LambdaQueryWrapper<Post>().eq(Post::getType, type).orderByDesc(Post::getId));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    /** 删除：级联删除步骤。 */
    @Transactional(rollbackFor = Exception.class)
    public void delete(long postId, long userId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BizException(404, "菜谱不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BizException(403, "无权删除他人菜谱");
        }
        measureMapper.deleteByPostId(postId);
        postMapper.deleteById(postId);
        postIndexService.delete(postId);
    }

    private PostVO assemble(Post post) {
        PostVO vo = new PostVO();
        vo.setId(post.getId());
        vo.setTitle(post.getTitle());
        vo.setImage(post.getImage());
        vo.setUserId(post.getUserId());
        vo.setNickname(post.getNickname());
        vo.setUsername(post.getUsername());
        vo.setHistory(post.getHistory());
        vo.setContent(post.getContent());
        vo.setNutrition(post.getNutrition());
        vo.setType(post.getType());
        vo.setLikes(post.getLikes());
        vo.setCreateTime(post.getCreateTime());
        vo.setIngredients(parseIngredients(post.getIngredient()));
        List<Measure> measures = measureMapper.selectByPostId(post.getId());
        vo.setMeasures(measures.stream().map(m -> {
            MeasureDTO dto = new MeasureDTO();
            dto.setNumber(m.getNumber());
            dto.setContent(m.getContent());
            dto.setPicture(m.getPicture());
            return dto;
        }).toList());
        return vo;
    }

    private String toJson(List<IngredientDTO> ingredients) {
        if (ingredients == null) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(ingredients);
        } catch (JsonProcessingException e) {
            throw new BizException("食材数据格式错误");
        }
    }

    private List<IngredientDTO> parseIngredients(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return List.of(objectMapper.readValue(json, IngredientDTO[].class));
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }
}
