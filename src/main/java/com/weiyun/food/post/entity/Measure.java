package com.weiyun.food.post.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 菜谱步骤。
 */
@Data
@TableName("measure")
public class Measure implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Integer number;
    private String content;
    private String picture;
    private Long postId;
}
