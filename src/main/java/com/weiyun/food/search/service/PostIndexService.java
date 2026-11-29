package com.weiyun.food.search.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.weiyun.food.post.entity.Post;
import com.weiyun.food.post.mapper.PostMapper;
import com.weiyun.food.search.config.SearchProperties;
import com.weiyun.food.search.document.PostDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

/**
 * ES 索引维护：建索引（IK 分词）、单条双写、全量重建。
 * 所有 ES 操作容错，失败只记日志不影响主业务。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostIndexService implements ApplicationRunner {

    private final RestClient esClient;
    private final ObjectMapper objectMapper;
    private final SearchProperties properties;
    private final PostMapper postMapper;

    private String index() {
        return properties.getEs().getIndex();
    }

    /** 启动后按需全量重建索引。 */
    @Override
    public void run(ApplicationArguments args) {
        if (!properties.getEs().isReindexOnStart()) {
            return;
        }
        try {
            ensureIndex();
            reindexAll();
        } catch (Exception e) {
            log.warn("[ES] 启动重建索引失败，搜索将返回空或降级: {}", e.getMessage());
        }
    }

    /** 创建索引：ik_max_word 索引分词 + ik_smart 查询分词。 */
    public void ensureIndex() {
        // HEAD 不存在索引时 ES 返回 404，需用 exchange 取状态码，不能用 retrieve（会抛异常）
        boolean exists = esClient.head()
                .uri("/{index}", index())
                .exchange((req, res) -> res.getStatusCode().is2xxSuccessful());
        if (exists) {
            log.info("[ES] 索引 {} 已存在", index());
            return;
        }
        String settings = """
                {
                  "settings": {
                    "number_of_shards": 1,
                    "number_of_replicas": 0,
                    "analysis": {
                      "analyzer": {
                        "ik_index": { "type": "custom", "tokenizer": "ik_max_word" },
                        "ik_search": { "type": "custom", "tokenizer": "ik_smart" }
                      }
                    }
                  },
                  "mappings": {
                    "properties": {
                      "id":         { "type": "long" },
                      "title":      { "type": "text", "analyzer": "ik_index", "search_analyzer": "ik_search" },
                      "content":    { "type": "text", "analyzer": "ik_index", "search_analyzer": "ik_search" },
                      "ingredient": { "type": "text", "analyzer": "ik_index", "search_analyzer": "ik_search" },
                      "nickname":   { "type": "keyword" },
                      "type":       { "type": "integer" },
                      "likes":      { "type": "integer" },
                      "createTime": { "type": "keyword" }
                    }
                  }
                }
                """;
        esClient.put()
                .uri("/{index}", index())
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(settings)
                .retrieve()
                .toBodilessEntity();
        log.info("[ES] 索引 {} 创建成功", index());
    }

    /** 单条更新索引（发帖后调用）。 */
    public void upsert(Post post) {
        try {
            PostDocument doc = toDocument(post);
            String json = objectMapper.writeValueAsString(doc);
            esClient.put()
                    .uri("/{index}/_doc/{id}", index(), post.getId())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(json)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("[ES] 索引单条失败 id={}: {}", post.getId(), e.getMessage());
        }
    }

    /** 单条删除索引（删帖后调用）。 */
    public void delete(Long postId) {
        try {
            esClient.delete()
                    .uri("/{index}/_doc/{id}", index(), postId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("[ES] 删除索引失败 id={}: {}", postId, e.getMessage());
        }
    }

    /** 全量重建：从 MySQL 拉所有帖子写入 ES。 */
    public int reindexAll() {
        List<Post> posts = postMapper.selectList(new LambdaQueryWrapper<Post>().orderByDesc(Post::getId));
        if (posts.isEmpty()) {
            log.info("[ES] 无数据可重建");
            return 0;
        }
        StringBuilder bulk = new StringBuilder();
        for (Post post : posts) {
            bulk.append("{\"index\":{\"_id\":\"").append(post.getId()).append("\"}}\n");
            try {
                bulk.append(objectMapper.writeValueAsString(toDocument(post))).append("\n");
            } catch (Exception e) {
                log.warn("[ES] 序列化跳过 id={}", post.getId());
            }
        }
        String response = esClient.post()
                .uri("/{index}/_bulk?refresh=true", index())
                .contentType(org.springframework.http.MediaType.parseMediaType("application/x-ndjson"))
                .body(bulk.toString())
                .retrieve()
                .body(String.class);
        boolean errors = false;
        try {
            JsonNode root = objectMapper.readTree(response);
            errors = root.path("errors").asBoolean(false);
        } catch (Exception ignored) {
        }
        log.info("[ES] 全量重建 {} 条，errors={}", posts.size(), errors);
        return posts.size();
    }

    private PostDocument toDocument(Post post) {
        PostDocument doc = new PostDocument();
        doc.setId(post.getId());
        doc.setTitle(post.getTitle());
        doc.setContent(post.getContent());
        doc.setIngredient(post.getIngredient());
        doc.setNickname(post.getNickname());
        doc.setType(post.getType());
        doc.setLikes(post.getLikes());
        doc.setCreateTime(post.getCreateTime() == null ? null : post.getCreateTime().toString());
        return doc;
    }
}
