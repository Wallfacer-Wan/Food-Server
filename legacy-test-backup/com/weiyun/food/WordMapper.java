package com.weiyun.food;

import org.redisson.api.mapreduce.RCollectionMapper;
import org.redisson.api.mapreduce.RCollector;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/11/1 - 14:51
 * @Version:v1.0
 */
public class WordMapper implements RCollectionMapper<String, String, Integer> {

    @Override
    public void map(String value, RCollector<String, Integer> collector) {
        String[] words = value.split("[^a-zA-Z]");
        for (String word : words) {
            collector.emit(word, 1);
        }
    }

}
