package com.weiyun.food.attention.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.weiyun.food.attention.entity.Attention;
import com.weiyun.food.attention.mapper.AttentionMapper;
import com.weiyun.food.common.exception.BizException;
import com.weiyun.food.user.entity.User;
import com.weiyun.food.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 关注服务：基于 MySQL attention 表，唯一键防重复。
 */
@Service
@RequiredArgsConstructor
public class AttentionService {

    private final AttentionMapper attentionMapper;
    private final UserMapper userMapper;

    /** 关注/取关切换，返回操作后状态：1=已关注, 0=已取消。 */
    @Transactional(rollbackFor = Exception.class)
    public int toggle(long fanId, long attentionId) {
        if (fanId == attentionId) {
            throw new BizException(400, "不能关注自己");
        }
        if (userMapper.selectById(attentionId) == null) {
            throw new BizException(404, "用户不存在");
        }
        var wrapper = new LambdaQueryWrapper<Attention>()
                .eq(Attention::getFanId, fanId)
                .eq(Attention::getAttentionId, attentionId);
        Attention existing = attentionMapper.selectOne(wrapper);
        if (existing != null) {
            attentionMapper.deleteById(existing.getId());
            return 0;
        }
        Attention record = new Attention();
        record.setFanId(fanId);
        record.setAttentionId(attentionId);
        attentionMapper.insert(record);
        return 1;
    }

    /** 我的关注列表（user IDs）。 */
    public List<Long> followingIds(long fanId) {
        return attentionMapper.selectByFanId(fanId).stream()
                .map(Attention::getAttentionId).toList();
    }

    /** 我的粉丝列表（user IDs）。 */
    public List<Long> followerIds(long attentionId) {
        return attentionMapper.selectByAttentionId(attentionId).stream()
                .map(Attention::getFanId).toList();
    }

    public boolean isFollowing(long fanId, long attentionId) {
        Long count = attentionMapper.selectCount(new LambdaQueryWrapper<Attention>()
                .eq(Attention::getFanId, fanId)
                .eq(Attention::getAttentionId, attentionId));
        return count != null && count > 0;
    }
}
