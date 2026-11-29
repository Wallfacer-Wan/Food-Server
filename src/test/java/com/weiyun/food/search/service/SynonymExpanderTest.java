package com.weiyun.food.search.service;

import com.weiyun.food.search.config.SearchProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SynonymExpanderTest {

    private SynonymExpander expander;

    @BeforeEach
    void setUp() {
        SearchProperties props = new SearchProperties();
        props.setSynonyms(List.of(
                "番茄,西红柿,蕃茄",
                "土豆,马铃薯,洋芋",
                "鸡蛋,蛋"
        ));
        expander = new SynonymExpander(props);
    }

    @Test
    void expandsTomatoSynonyms() {
        List<String> terms = expander.expand("番茄炒蛋");
        assertTrue(terms.contains("番茄"));
        assertTrue(terms.contains("西红柿"));
        assertTrue(terms.contains("蕃茄"));
        assertTrue(terms.contains("鸡蛋")); // "蛋" 命中鸡蛋组
        assertTrue(terms.contains("蛋"));
    }

    @Test
    void keepsOriginalWhenNoSynonym() {
        List<String> terms = expander.expand("红烧肉");
        assertEquals(List.of("红烧肉"), terms);
    }

    @Test
    void handlesNullAndBlank() {
        assertTrue(expander.expand(null).isEmpty());
        assertTrue(expander.expand("  ").isEmpty());
    }

    @Test
    void deduplicatesTerms() {
        List<String> terms = expander.expand("土豆");
        long count = terms.stream().filter(t -> t.equals("土豆")).count();
        assertEquals(1, count);
        assertTrue(terms.contains("马铃薯"));
        assertTrue(terms.contains("洋芋"));
    }
}
