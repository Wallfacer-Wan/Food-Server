package com.weiyun.food;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.redisson.api.RList;
import org.redisson.api.RedissonClient;
import org.redisson.api.mapreduce.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Iterator;
import java.util.Map;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/11/1 - 14:13
 * @Version:v1.0
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ContextConfiguration(classes = Food2Application.class)
public class RedissonTest {

    @Autowired
    private RedissonClient redissonClient;

    @Test
    public void test() {
        System.out.println(redissonClient);
        RList<String> list = redissonClient.getList("WordList");
        list.add("Alice was beginning to get very tired");
        list.add("of sitting by her sister on the bank and");
        list.add("of having nothing to do once or twice she");
        list.add("had peeped into the book her sister was reading");
        list.add("but it had no pictures or conversations in it");
        list.add("and what is the use of a book");
        list.add("thought Alice without pictures or conversation");

        RCollectionMapReduce<String, String, Integer> mapReduce
                = list.<String, Integer>mapReduce()
                .mapper(new WordMapper())
                .reducer(new WordReducer());

        // 统计词频
        Map<String, Integer> mapToNumber = mapReduce.execute();
        // 统计字数
        Integer totalWordsAmount = mapReduce.execute(new WordCollator());

        System.out.println(mapToNumber.toString());
        System.out.println(totalWordsAmount);

    }
}
