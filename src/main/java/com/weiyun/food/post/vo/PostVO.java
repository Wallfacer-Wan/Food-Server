package com.weiyun.food.post.vo;

import com.weiyun.food.post.dto.IngredientDTO;
import com.weiyun.food.post.dto.MeasureDTO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱详情视图：含解析后的食材与步骤。
 */
@Data
public class PostVO {

    private Long id;
    private String title;
    private String image;
    private Long userId;
    private String nickname;
    private String username;
    private String history;
    private String content;
    private String nutrition;
    private Integer type;
    private Integer likes;
    private LocalDateTime createTime;
    private List<IngredientDTO> ingredients;
    private List<MeasureDTO> measures;
}
