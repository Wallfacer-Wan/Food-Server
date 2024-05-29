package com.weiyun.food.service.impl;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weiyun.food.mapper.MeasureMapper;
import com.weiyun.food.pojo.Measure;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
@Service
public class MeasureServiceImpl extends ServiceImpl<MeasureMapper, Measure> implements IService<Measure> {

}
