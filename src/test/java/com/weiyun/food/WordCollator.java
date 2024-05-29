package com.weiyun.food;

import org.redisson.api.mapreduce.RCollator;

import java.util.Map;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/11/1 - 14:52
 * @Version:v1.0
 */
public class WordCollator implements RCollator<String, Integer, Integer> {

    @Override
    public Integer collate(Map<String, Integer> resultMap) {
        int result = 0;
        for (Integer count : resultMap.values()) {
            result += count;
        }
        return result;
    }

}