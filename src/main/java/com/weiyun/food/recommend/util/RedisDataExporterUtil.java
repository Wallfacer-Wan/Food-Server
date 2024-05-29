package com.weiyun.food.recommend.util;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2024/5/28 - 12:37
 * @Version:v1.0
 */

import com.weiyun.food.recommend.ItemCFDriver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Set;

@Component
public class RedisDataExporterUtil {

    @Autowired
    private StringRedisTemplate redisTemplate;

    public void exportDataToFile() throws IOException {
        // 打开文件以写入数据
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ItemCFDriver.baseDir + "input\\test_data.txt", false))) { // true 表示追加模式
            // 假设我们有一个 action 的集合
            String[] actions = {"click", "like", "collect", "coin", "share"};

            // 遍历所有 actions
            for (String action : actions) {
                // 使用SCAN命令进行模糊查询，匹配所有action:entity:1:*的键
                Set<String> keys = redisTemplate.keys(action + ":entity:1:*");

                // 遍历所有匹配的键
                for (String key : keys) {
                    // 提取itemId
                    String[] parts = key.split(":");
                    if (parts.length >= 4 && action.equals(parts[0]) && "entity".equals(parts[1]) && "1".equals(parts[2])) {
                        String itemId = parts[3];

                        // 使用ZSetOperations获取所有userId和score
                        Set<String> userIds = redisTemplate.opsForZSet().range(key, 0, -1);

                        // 遍历所有userId
                        for (String userId : userIds) {
                            // 写入文件
                            writer.write(itemId + "," + userId + "," + action);
                            writer.newLine();
                        }
                    }
                }
            }
        }
    }
}
