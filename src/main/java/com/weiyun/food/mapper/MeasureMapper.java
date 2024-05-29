package com.weiyun.food.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weiyun.food.pojo.Measure;

import java.util.List;

/**
 * <p>
 * Mapper 接口
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
public interface MeasureMapper extends BaseMapper<Measure> {
    void insertForeach(List<Measure> measures);

    List<Measure> selectByPostId(Integer id);

    int deleteByPostId(Integer id);

}
