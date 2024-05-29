package com.weiyun.food.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="Post对象", description="")
@Document(indexName = "post",type = "_doc",shards = 6,replicas = 3)
@Mapping(mappingPath = "elasticSearch_mapping.json")
public class Post implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @Id
    private Integer id;

    @ApiModelProperty(value = "标题")
//    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_smart")
    private String title;

    @ApiModelProperty(value = "封面图片url")
//    @MultiField(mainField = @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_smart"),
//            otherFields = @InnerField(type = FieldType.Keyword,suffix = "suggest"))
    private String image;

    @ApiModelProperty(value = "发帖用户id")
//    @Field(type = FieldType.Integer)
    private Integer userId;

    @ApiModelProperty(value = "发贴者昵称")
//    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_smart")
    private String nickname;

    @ApiModelProperty(value = "发贴者账号")
//    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_smart")
    private String username;

    @ApiModelProperty(value = "故事")
//    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_smart")
    private String history;

    @ApiModelProperty(value = "内容")
//    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_smart")
    private String content;

    @ApiModelProperty(value = "食材json,记得转义,不然报错")
//    @Field(type = FieldType.Text,analyzer = "ik_max_word",searchAnalyzer = "ik_smart")
    private String ingredient;

    @ApiModelProperty(value = "创建时间")
//    @Field(type = FieldType.Date)
    private Date createTime;

    @ApiModelProperty(value = "点赞数")
//    @Field(type = FieldType.Integer)
    private Integer likes;

    @ApiModelProperty(value = "文章类型")
//    @Field(type = FieldType.Integer)
    private Integer type;

}
