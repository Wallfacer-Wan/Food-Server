package com.weiyun.food.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weiyun.food.mapper.AttentionMapper;
import com.weiyun.food.mapper.UserMapper;
import com.weiyun.food.pojo.Attention;
import com.weiyun.food.pojo.User;
import com.weiyun.food.service.AttentionService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jie
 * @since 2021-10-29
 */
@Service
public class AttentionServiceImpl extends ServiceImpl<AttentionMapper, Attention> implements AttentionService {

    @Resource
    private UserMapper userMapper;

    @Override
    public List<User> getFans(Integer id) {
        return userMapper.selectFanUser(id);
    }

    @Override
    public List<User> getAttentions(Integer id) {
        return userMapper.selectAttentionUser(id);
    }
}
