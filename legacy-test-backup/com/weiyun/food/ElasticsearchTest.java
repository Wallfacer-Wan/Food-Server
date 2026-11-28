package com.weiyun.food;

import com.tdunning.math.stats.Sort;
import com.weiyun.food.mapper.PostMapper;
import com.weiyun.food.pojo.Post;
import com.weiyun.food.repository.PostRepository;
import org.elasticsearch.action.search.ReduceSearchPhaseException;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchResultMapper;
import org.springframework.data.elasticsearch.core.aggregation.AggregatedPage;
import org.springframework.data.elasticsearch.core.aggregation.impl.AggregatedPageImpl;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.SearchQuery;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/22 - 9:03
 * @Version:v1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration(classes = Food2Application.class)
public class ElasticsearchTest {

    @Resource
    private PostMapper postMapper;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private ElasticsearchTemplate elasticsearchTemplate;

    @Test
    public void testInsert(){
        postRepository.save(postMapper.selectById(4));
        postRepository.save(postMapper.selectById(5));
        postRepository.save(postMapper.selectById(6));
        postRepository.save(postMapper.selectById(7));
        postRepository.save(postMapper.selectById(8));
        postRepository.save(postMapper.selectById(9));
        postRepository.save(postMapper.selectById(10));
    }

    @Test
    public void testSearchByRepository(){
        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.multiMatchQuery("包子","title","history","content","ingredient"))
                .withSort(SortBuilders.fieldSort("likes").order(SortOrder.DESC))
                .withSort(SortBuilders.fieldSort("createTime").order(SortOrder.DESC))
                .withPageable(PageRequest.of(0,10))
                .withHighlightFields(
                        new HighlightBuilder.Field("title").preTags("<>").postTags("<>"),
                        new HighlightBuilder.Field("history").preTags("<>").postTags("<>"),
                        new HighlightBuilder.Field("content").preTags("<>").postTags("<>")
                ).build();

        Page<Post> page = postRepository.search(query);
        System.out.println(page.getTotalPages());
        System.out.println(page.getTotalElements());
        System.out.println(page.getNumber());
        System.out.println(page.getSize());
        System.out.println(page.getContent());
        for (Post post: page) {
            System.out.println(post);
        }
    }

    @Test
    public void testSearchByTemplate(){
        SearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.multiMatchQuery("包子","title","history","content","ingredient"))
                .withSort(SortBuilders.fieldSort("likes").order(SortOrder.DESC))
                .withSort(SortBuilders.fieldSort("createTime").order(SortOrder.DESC))
                .withPageable(PageRequest.of(0,10))
                .withHighlightFields(
                        new HighlightBuilder.Field("title").preTags("<>").postTags("<>"),
                        new HighlightBuilder.Field("history").preTags("<>").postTags("<>"),
                        new HighlightBuilder.Field("content").preTags("<>").postTags("<>")
                ).build();

        Page<Post> page = elasticsearchTemplate.queryForPage(query, Post.class, new SearchResultMapper() {
            @Override
            public <T> AggregatedPage<T> mapResults(SearchResponse searchResponse, Class<T> aClass, Pageable pageable) {
                SearchHits hits = searchResponse.getHits();
                if (hits.getTotalHits()<=0) return null;
                List<Post> list = new ArrayList<>();
                for (SearchHit hit : hits) {
                    Post post = new Post();
                    String id = hit.getSourceAsMap().get("id").toString();
                    post.setId(Integer.parseInt(id));

                    String title = hit.getSourceAsMap().get("title").toString();
                    post.setTitle(title);

                    String history = hit.getSourceAsMap().get("history").toString();
                    post.setHistory(history);

                    String content = hit.getSourceAsMap().get("content").toString();
                    post.setContent(content);

                    String ingredient = hit.getSourceAsMap().get("ingredient").toString();
                    post.setIngredient(ingredient);

                    //处理高亮显示结果
                    HighlightField titleField = hit.getHighlightFields().get("title");
                    if (titleField != null){
                        post.setTitle(titleField.getFragments()[0].toString());
                    }
                    HighlightField historyField = hit.getHighlightFields().get("history");
                    if (historyField != null){
                        post.setHistory(historyField.getFragments()[0].toString());
                    }
                    HighlightField contentField = hit.getHighlightFields().get("content");
                    if (contentField != null){
                        post.setContent(contentField.getFragments()[0].toString());
                    }
                    HighlightField ingredientField = hit.getHighlightFields().get("ingredient");
                    if (ingredientField != null){
                        post.setIngredient(ingredientField.getFragments()[0].toString());
                    }

                    list.add(post);
                }
                return new AggregatedPageImpl(list,pageable,hits.getTotalHits(), searchResponse.getAggregations(),searchResponse.getScrollId(),hits.getMaxScore());
            }
        });
        System.out.println(page.getTotalPages());
        System.out.println(page.getTotalElements());
        System.out.println(page.getNumber());
        System.out.println(page.getSize());
        System.out.println(page.getContent());
        for (Post post: page) {
            System.out.println(post);
        }
    }
}
