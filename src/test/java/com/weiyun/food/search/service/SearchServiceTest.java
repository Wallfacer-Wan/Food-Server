package com.weiyun.food.search.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.weiyun.food.search.config.SearchProperties;
import com.weiyun.food.search.document.PostDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchServiceTest {

    private SearchService service;

    @BeforeEach
    void setUp() {
        SearchProperties props = new SearchProperties();
        props.getSynonyms().add("番茄,西红柿");
        service = new SearchService(
                RestClient.builder().baseUrl("http://localhost:9200").build(),
                new ObjectMapper(),
                props,
                new SynonymExpander(props));
    }

    @Test
    void queryUsesWeightedFieldsAndShouldClauses() {
        String json = service.buildQuery(List.of("番茄", "西红柿"), 10);
        assertTrue(json.contains("title^3"));
        assertTrue(json.contains("ingredient^2"));
        assertTrue(json.contains("\"minimum_should_match\": 1"));
        assertTrue(json.contains("番茄"));
        assertTrue(json.contains("西红柿"));
    }

    @Test
    void rerankPutsHigherScoreFirst() {
        PostDocument low = doc(1L, 1f, 0, LocalDateTime.now().minusDays(40));
        PostDocument high = doc(2L, 8f, 50, LocalDateTime.now());
        List<PostDocument> ranked = service.rerank(List.of(low, high));
        assertEquals(2L, ranked.get(0).getId());
        assertEquals(1L, ranked.get(1).getId());
    }

    @Test
    void freshnessDecaysOver30Days() {
        double now = service.freshness(LocalDateTime.now().toString());
        double old = service.freshness(LocalDateTime.now().minusDays(30).toString());
        double neutral = service.freshness(null);
        assertTrue(now > old);
        assertEquals(0.3, neutral, 0.001);
    }

    @Test
    void bm25NormalizationBounded() {
        assertTrue(service.normalize(0f) == 0);
        assertTrue(service.normalize(100f) <= 1.0);
        assertTrue(service.normalize(5f) > service.normalize(1f));
    }

    private PostDocument doc(Long id, float score, int likes, LocalDateTime time) {
        PostDocument d = new PostDocument();
        d.setId(id);
        d.setScore(score);
        d.setLikes(likes);
        d.setCreateTime(time.toString());
        return d;
    }
}
