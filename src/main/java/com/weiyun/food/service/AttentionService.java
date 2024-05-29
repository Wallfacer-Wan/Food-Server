package com.weiyun.food.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weiyun.food.pojo.Attention;
import com.weiyun.food.pojo.User;

import java.util.List;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author jie
 * @since 2021-10-29
 */
public interface AttentionService extends IService<Attention> {

    List<User> getFans(Integer id);

    List<User> getAttentions(Integer id);

}
