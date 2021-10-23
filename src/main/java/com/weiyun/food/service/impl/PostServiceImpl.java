package com.weiyun.food.service.impl;

import com.weiyun.food.mapper.MeasureMapper;
import com.weiyun.food.pojo.Measure;
import com.weiyun.food.pojo.Post;
import com.weiyun.food.mapper.PostMapper;
import com.weiyun.food.pojo.PostVo;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.PostService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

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
}
