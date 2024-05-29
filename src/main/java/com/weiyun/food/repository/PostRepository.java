package com.weiyun.food.repository;

import com.weiyun.food.pojo.Post;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/22 - 9:00
 * @Version:v1.0
 */
@Repository
public interface PostRepository extends ElasticsearchRepository<Post,Integer> {

}
