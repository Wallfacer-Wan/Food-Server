package com.weiyun.food.pojo;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 
 * </p>
 *
 * @author jie
 * @since 2021-10-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="Measure对象", description="")
public class Measure implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    @ApiModelProperty(value = "步骤号")
    private Integer number;

    @ApiModelProperty(value = "步骤")
    private String content;

    @ApiModelProperty(value = "步骤图url")
    private String picture;

    @ApiModelProperty(value = "文章id")
    @JsonIgnore
    private Integer postId;


}
