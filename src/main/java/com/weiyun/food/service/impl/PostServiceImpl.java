package com.weiyun.food.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weiyun.food.mapper.MeasureMapper;
import com.weiyun.food.mapper.PostMapper;
import com.weiyun.food.pojo.Measure;
import com.weiyun.food.pojo.Post;
import com.weiyun.food.pojo.PostVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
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
        return new PostVo(post,measures);
    }

    @Override
    public List<PostVo> getArticleByUserId(int id) {
        List<Post> posts = postMapper.selectByUserId(id);
        List<PostVo> postVos;
        postVos = posts.stream().map(post -> {
            List<Measure> measures = measureMapper.selectByPostId(post.getId());
            return new PostVo(post,measures);
        }).collect(Collectors.toList());
        return postVos;
    }

    @Override
    public List<PostVo> getArticleByType(int type) {
        List<Post> posts = postMapper.selectByType(type);
        List<PostVo> postVos;
        postVos = posts.stream().map(post -> {
            List<Measure> measures = measureMapper.selectByPostId(post.getId());
            return new PostVo(post,measures);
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
}
