package com.weiyun.food.post.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 发帖请求：食材列表 + 步骤列表在服务端组装入库。
 */
@Data
public class PostCreateRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    private String image;

    private String history;

    private String content;

    private String nutrition;

    @NotNull(message = "类型不能为空")
    private Integer type;

    @Valid
    private List<IngredientDTO> ingredients;

    @Valid
    private List<MeasureDTO> measures;
}
