package com.weiyun.food.controller;

import com.weiyun.food.pojo.Post;
import com.weiyun.food.pojo.RespBean;
import com.weiyun.food.service.ElasticsearchService;
import io.swagger.annotations.ApiOperation;
import org.elasticsearch.search.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/22 - 11:38
 * @Version:v1.0
 */
@RestController
@RequestMapping("/search")
@CrossOrigin
public class SearchController {

    @Autowired
    private ElasticsearchService searchService;

    @GetMapping("/post/{keyword}/{current}/{limit}")
    @ApiOperation("全文搜索获取食谱")
    public RespBean search(@PathVariable("keyword") String keyword,@PathVariable("current") int current,@PathVariable("limit") int limit){
        Page<Post> posts = searchService.searchPost(keyword, current, limit);
        return RespBean.success("posts", posts);
    }

    @GetMapping("/suggest/{searchPrefix}/{suggestMaxCount}")
    @ApiOperation("全文搜索建议")
    public RespBean suggest(@PathVariable("searchPrefix") String searchPrefix,@PathVariable("suggestMaxCount")  int suggestMaxCount){
        List<String> suggests = searchService.searchSuggest("title.suggest", searchPrefix, suggestMaxCount);
        return RespBean.success("suggests", suggests);
    }

    @GetMapping("/prefixQuery/{searchPrefix}/{suggestMaxCount}")
    @ApiOperation("匹配短语前缀查询")
    public RespBean suggest1(@PathVariable("searchPrefix") String searchPrefix,@PathVariable("suggestMaxCount")  int suggestMaxCount){
        List<Post> suggests = searchService.prefixQuery("title", searchPrefix, suggestMaxCount);
        return RespBean.success("suggests", suggests);
    }
}
