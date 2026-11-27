package com.weiyun.food.service;

import com.weiyun.food.pojo.Post;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/22 - 11:10
 * @Version:v1.0
 */
public interface ElasticsearchService {

    void savePost(Post post);

    void deletePost(int id);

    Page<Post> searchPost(String keyword, int current, int limit);

    List<String> searchSuggest(String suggestField, String searchPrefix, int suggestMaxCount);

    List<Post> prefixQuery(String suggestField, String searchPrefix, int suggestMaxCount);

    List<String> searchHistory();

    List<String> searchHot();
}
