package com.weiyun.food.search.controller;

import com.weiyun.food.common.page.PageResult;
import com.weiyun.food.common.response.RespBean;
import com.weiyun.food.search.document.PostDocument;
import com.weiyun.food.search.service.PostIndexService;
import com.weiyun.food.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 搜索接口：公开访问，游客也能搜。 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final PostIndexService postIndexService;

    @GetMapping
    public RespBean<PageResult<PostDocument>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return RespBean.ok(searchService.search(q, current, size));
    }

    /** 手动触发全量重建（运维接口，本机调试用）。 */
    @PostMapping("/reindex")
    public RespBean<Integer> reindex() {
        return RespBean.ok(postIndexService.reindexAll());
    }
}
