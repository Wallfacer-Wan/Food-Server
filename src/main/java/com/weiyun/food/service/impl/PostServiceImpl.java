package com.weiyun.food.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weiyun.food.mapper.MeasureMapper;
import com.weiyun.food.mapper.PostMapper;
import com.weiyun.food.pojo.*;
import com.weiyun.food.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Autowired
    private PostMapper postMapper;
    @Autowired
    private MeasureMapper measureMapper;

    @Override
    @Transactional
    public RespBean postArticle(PostVo postVo) {
        Post post = postVo.getPost();
        post.setCreateTime(new Date());
        post.setId(0);
        post.setLikes(0);
        int insert = postMapper.insert(post);
        List<Measure> measures = postVo.getMeasures();
        measures.forEach(measure -> {
            measure.setId(0);
            measure.setPostId(post.getId());
        });
        measureMapper.insertForeach(measures);
        return RespBean.success("发布成功");
    }

    @Override
    public PostVo getArticleById(int id) {
        Post post = postMapper.selectById(id);
        List<Measure> measures = measureMapper.selectByPostId(post.getId());
        PostVo postVo = new PostVo(post, measures);
        postVo.setIngredients(getIngredientsByJson(post.getIngredient()));
        return postVo;
    }

    @Override
    public List<PostVo> getArticleByUserId(int id) {
        List<Post> posts = postMapper.selectByUserId(id);
        List<PostVo> postVos;
        postVos = posts.stream().map(post -> {
            List<Measure> measures = measureMapper.selectByPostId(post.getId());
            PostVo postVo = new PostVo(post, measures);
            postVo.setIngredients(getIngredientsByJson(post.getIngredient()));
            return postVo;
        }).collect(Collectors.toList());
        return postVos;
    }

    @Override
    public List<PostVo> getArticleByType(int type) {
        List<Post> posts = postMapper.selectByType(type);
        List<PostVo> postVos;
        postVos = posts.stream().map(post -> {
            List<Measure> measures = measureMapper.selectByPostId(post.getId());
            PostVo postVo = new PostVo(post, measures);
            postVo.setIngredients(getIngredientsByJson(post.getIngredient()));
            return postVo;
        }).collect(Collectors.toList());
        return postVos;
    }

    @Override
    public List<Post> getBriefs() {
        return postMapper.selectAllBriefs();
    }

    public List<Post> search(String name){
        return postMapper.selectByTitle("%"+name+"%");
    }

    private List<Ingredient> getIngredientsByJson(String json){
        Map<String,String> map = JSONObject.parseObject(json, Map.class);
        List<Ingredient> ingredientList = new ArrayList<>();
        for (Map.Entry<String,String> entry: map.entrySet()){
            Ingredient ingredients = new Ingredient();
            ingredients.setName(entry.getKey());
            ingredients.setAmount(entry.getValue());
            ingredientList.add(ingredients);
        }
        return ingredientList;
    }
}
