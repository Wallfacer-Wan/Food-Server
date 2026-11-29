package com.weiyun.food.search.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** 搜索域配置：ES 连接参数 + 食材同义词组。 */
@Data
@Component
@ConfigurationProperties(prefix = "search")
public class SearchProperties {

    private Es es = new Es();
    private List<String> synonyms = new ArrayList<>();

    @Data
    public static class Es {
        private String uris = "http://localhost:9200";
        private String index = "food_posts";
        private int connectTimeoutMs = 3000;
        private int readTimeoutMs = 5000;
        private boolean reindexOnStart = true;
    }
}
