package com.weiyun.food.pojo;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value="PostVo对象", description="")
public class PostVo {

    private Post post;
    private List<Measure> measures;

}
