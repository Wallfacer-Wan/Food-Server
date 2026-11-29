package com.weiyun.food.search.document;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/** ES 索引文档：搜索所需的最小字段集，与 MySQL 实体解耦。 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PostDocument {

    private Long id;
    private String title;
    private String content;
    private String ingredient;
    private String nickname;
    private Integer type;
    private Integer likes;
    private String createTime;

    /** ES 返回的 _score，重排时作为 BM25 基础分。 */
    private Float score;

    /** 命中的食材名（查询扩展后用于解释）。 */
    private List<String> matchedIngredients;
}
