package com.weiyun.food.post.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 步骤项。
 */
@Data
public class MeasureDTO {

    @NotNull(message = "步骤号不能为空")
    private Integer number;

    private String content;

    private String picture;
}
