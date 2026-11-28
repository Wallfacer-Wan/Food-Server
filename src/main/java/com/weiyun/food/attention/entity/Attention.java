package com.weiyun.food.attention.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 关注关系实体。唯一键 (fan_id, attention_id)。
 */
@Data
@TableName("attention")
public class Attention implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long fanId;
    private Long attentionId;
}
