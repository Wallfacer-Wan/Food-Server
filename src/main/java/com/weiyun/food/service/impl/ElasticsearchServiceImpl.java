package com.weiyun.food.service.impl;

import com.weiyun.food.pojo.Post;
import com.weiyun.food.repository.PostRepository;
import com.weiyun.food.service.ElasticsearchService;
import org.elasticsearch.action.search.SearchRequestBuilder;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.search.suggest.Suggest;
import org.elasticsearch.search.suggest.SuggestBuilder;
import org.elasticsearch.search.suggest.completion.CompletionSuggestion;
import org.elasticsearch.search.suggest.completion.CompletionSuggestionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.SearchQuery;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/22 - 11:11
 * @Version:v1.0
 */
@Service
public class ElasticsearchServiceImpl implements ElasticsearchService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ElasticsearchTemplate elasticsearchTemplate;

    @Override
    public void savePost(Post post) {
        postRepository.save(post);
    }

    @Override
    public void deletePost(int id) {
        postRepository.deleteById(id);
    }

    @Override
    public Page<Post> searchPost(String keyword, int current, int limit) {
        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.multiMatchQuery(keyword, "title", "history", "content", "ingredient"))
                .withSort(SortBuilders.fieldSort("likes").order(SortOrder.DESC))
                .withSort(SortBuilders.fieldSort("createTime").order(SortOrder.DESC))
                .withHighlightFields(
                        new HighlightBuilder.Field("title").preTags("<>").postTags("<>"),
                        new HighlightBuilder.Field("history").preTags("<>").postTags("<>"),
                        new HighlightBuilder.Field("content").preTags("<>").postTags("<>")
                ).build();
        return postRepository.search(query);
    }

    @Override
    public List<String> searchSuggest(String suggestField, String searchPrefix, int suggestMaxCount) {
        CompletionSuggestionBuilder suggestionBuilderDistrict = new CompletionSuggestionBuilder(suggestField).prefix(searchPrefix).size(suggestMaxCount);
        SuggestBuilder suggestBuilder = new SuggestBuilder();
        suggestBuilder.addSuggestion("my_suggest", suggestionBuilderDistrict);//添加suggest

        SearchRequestBuilder requestBuilder = elasticsearchTemplate.getClient().prepareSearch("post")
                .setTypes("_doc").suggest(suggestBuilder);

        SearchResponse response = requestBuilder.get();
        Suggest suggest = response.getSuggest();//suggest实体

        Set<String> suggestSet = new HashSet<>();//set
        int maxSuggest = 0;
        if (suggest != null) {
            Suggest.Suggestion result = suggest.getSuggestion("my_suggest");//获取suggest,name任意string
            for (Object term : result.getEntries()) {
                if (term instanceof CompletionSuggestion.Entry) {
                    CompletionSuggestion.Entry item = (CompletionSuggestion.Entry) term;
                    if (!item.getOptions().isEmpty()) {
                        //若item的option不为空,循环遍历
                        for (CompletionSuggestion.Entry.Option option : item.getOptions()) {
                            String tip = option.getText().toString();
                            if (!suggestSet.contains(tip)) {
                                suggestSet.add(tip);
                                ++maxSuggest;
                            }
                        }
                    }
                }
                if (maxSuggest >= suggestMaxCount) {
                    break;
                }
            }
        }

        List<String> suggests = Arrays.asList(suggestSet.toArray(new String[]{}));

        return suggests;
    }

    @Override
    public List<Post> prefixQuery(String suggestField, String searchPrefix, int suggestMaxCount) {
        // 构建查询条件
        NativeSearchQueryBuilder queryBuilder = new NativeSearchQueryBuilder();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        QueryBuilder basicQuery = boolQueryBuilder.must(QueryBuilders.matchPhrasePrefixQuery(suggestField, searchPrefix).maxExpansions(suggestMaxCount));
        queryBuilder.withQuery(basicQuery);
        List<Post> list = elasticsearchTemplate.queryForList(queryBuilder.build(), Post.class);
        return list;
    }

    @Override
    public List<String> searchHistory() {
        return null;
    }

    @Override
    public List<String> searchHot() {
        return null;
    }

}
