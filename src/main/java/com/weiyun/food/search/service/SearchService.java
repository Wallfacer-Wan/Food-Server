package com.weiyun.food.search.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weiyun.food.common.page.PageResult;
import com.weiyun.food.search.config.SearchProperties;
import com.weiyun.food.search.document.PostDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 两阶段搜索：
 *  1) ES BM25 召回（title/content/ingredient 加权，同义词扩展）
 *  2) 业务重排（BM25 基础分 + 点赞热度 + 时间新鲜度），抑制纯热度马太效应。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final RestClient esClient;
    private final ObjectMapper objectMapper;
    private final SearchProperties properties;
    private final SynonymExpander synonymExpander;

    /** 搜索入口：召回 + 重排 + 分页（分页在召回集内做）。 */
    public PageResult<PostDocument> search(String keyword, int current, int size) {
        if (keyword == null || keyword.isBlank()) {
            return PageResult.of(List.of(), 0, current, size);
        }
        List<String> terms = synonymExpander.expand(keyword);
        // 召回多取一些，给重排留空间
        int recallSize = Math.max(size * current + size, 20);
        List<PostDocument> recalled = recall(terms, recallSize);
        List<PostDocument> reranked = rerank(recalled);
        long total = reranked.size();
        int from = Math.max(0, (current - 1) * size);
        int to = Math.min(from + size, reranked.size());
        List<PostDocument> page = from >= reranked.size() ? List.of() : reranked.subList(from, to);
        return PageResult.of(page, total, current, size);
    }

    /** 阶段一：ES BM25 召回。 */
    private List<PostDocument> recall(List<String> terms, int size) {
        String queryJson = buildQuery(terms, size);
        try {
            String body = esClient.post()
                    .uri("/{index}/_search", properties.getEs().getIndex())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(queryJson)
                    .retrieve()
                    .body(String.class);
            return parseHits(body);
        } catch (Exception e) {
            log.warn("[ES] 搜索召回失败，返回空: {}", e.getMessage());
            return List.of();
        }
    }

    /** 构造 multi_match 查询：title 权重最高，ingredient 次之，content 兜底，同义词 OR 扩展。 */
    String buildQuery(List<String> terms, int size) {
        StringBuilder orTerms = new StringBuilder();
        for (int i = 0; i < terms.size(); i++) {
            if (i > 0) {
                orTerms.append(' ');
            }
            orTerms.append(terms.get(i));
        }
        // 用 should 让同义词任一命中即可，minimum_should_match=1
        StringBuilder should = new StringBuilder();
        for (int i = 0; i < terms.size(); i++) {
            if (i > 0) {
                should.append(',');
            }
            should.append("{\"multi_match\":{\"query\":\"")
                  .append(escape(terms.get(i)))
                  .append("\",\"fields\":[\"title^3\",\"ingredient^2\",\"content\"],\"type\":\"best_fields\"}}");
        }
        return """
                {
                  "size": %d,
                  "query": {
                    "bool": {
                      "should": [%s],
                      "minimum_should_match": 1
                    }
                  },
                  "highlight": {
                    "fields": { "title": {}, "content": {} }
                  }
                }
                """.formatted(size, should);
    }

    /** 阶段二：业务重排，返回按最终分降序的文档列表。 */
    List<PostDocument> rerank(List<PostDocument> docs) {
        List<PostDocument> result = new ArrayList<>(docs);
        result.sort(Comparator.comparingDouble(this::finalScore).reversed());
        return result;
    }

    /**
     * 最终分 = BM25 归一化分 * 0.6 + 热度 * 0.25 + 新鲜度 * 0.15。
     * 热度用 log(1+likes) 抑制马太效应；新鲜度用 30 天线性衰减。
     */
    double finalScore(PostDocument doc) {
        double bm25 = normalize(doc.getScore() == null ? 0f : doc.getScore());
        int likes = doc.getLikes() == null ? 0 : doc.getLikes();
        double popularity = Math.log1p(likes) / Math.log1p(1000.0);
        double freshness = freshness(doc.getCreateTime());
        return bm25 * 0.6 + clamp(popularity) * 0.25 + freshness * 0.15;
    }

    /** BM25 分数压缩到 0~1（ES BM25 无上界，用 tanh 近似归一化）。 */
    double normalize(float score) {
        if (score <= 0) {
            return 0;
        }
        return Math.tanh(score / 10.0);
    }

    /** 近 30 天线性新鲜度，越新越接近 1；无时间返回 0.3 中性值。 */
    double freshness(String createTime) {
        if (createTime == null || createTime.isBlank()) {
            return 0.3;
        }
        try {
            java.time.LocalDateTime t = java.time.LocalDateTime.parse(createTime);
            long days = java.time.Duration.between(t, java.time.LocalDateTime.now()).toDays();
            return clamp(1.0 - days / 30.0);
        } catch (Exception e) {
            return 0.3;
        }
    }

    private double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** 解析 ES _search 响应 hits。 */
    private List<PostDocument> parseHits(String body) {
        List<PostDocument> docs = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode hits = root.path("hits").path("hits");
            for (JsonNode hit : hits) {
                JsonNode source = hit.get("_source");
                if (source == null) {
                    continue;
                }
                PostDocument doc = objectMapper.treeToValue(source, PostDocument.class);
                doc.setScore((float) hit.path("_score").asDouble(0));
                docs.add(doc);
            }
        } catch (Exception e) {
            log.warn("[ES] 解析搜索结果失败: {}", e.getMessage());
        }
        return docs;
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
