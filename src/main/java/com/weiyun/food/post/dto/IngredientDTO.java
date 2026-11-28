package com.weiyun.food.post.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 食材项。
 */
@Data
public class IngredientDTO {

    @NotBlank(message = "食材名不能为空")
    private String name;

    private String amount;
}
