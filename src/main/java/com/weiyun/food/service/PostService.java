package com.weiyun.food.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weiyun.food.pojo.Post;
import com.weiyun.food.pojo.PostVo;
import com.weiyun.food.pojo.RespBean;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
public interface PostService extends IService<Post> {

    RespBean postArticle(PostVo postVo);

    PostVo getArticleById(int id);

    List<PostVo> getArticleByUserId(int id);

    List<PostVo> getArticleByType(int type);

    List<Post> getBriefs();

    List<Post> search(String title);

}
