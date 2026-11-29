package com.weiyun.food.search.service;

import com.weiyun.food.search.config.SearchProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 食材同义词扩展：把查询词按同义词组扩展成 OR 查询，提升召回。
 * 例：查"番茄" → ["番茄","西红柿","蕃茄"]。
 */
@Component
@RequiredArgsConstructor
public class SynonymExpander {

    private final SearchProperties properties;

    /** 返回扩展后的词列表（含原词，去重）。 */
    public List<String> expand(String query) {
        List<String> result = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return result;
        }
        String trimmed = query.trim();
        result.add(trimmed);
        for (String group : properties.getSynonyms()) {
            String[] words = group.split(",");
            for (String word : words) {
                if (trimmed.contains(word.trim())) {
                    for (String w : words) {
                        String candidate = w.trim();
                        if (!candidate.isEmpty() && !result.contains(candidate)) {
                            result.add(candidate);
                        }
                    }
                    break;
                }
            }
        }
        return result;
    }
}
