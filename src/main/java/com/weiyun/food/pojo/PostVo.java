package com.weiyun.food.pojo;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@ApiModel(value="PostVo对象", description="")
public class PostVo {
    private Post post;
    private List<Measure> measures;
    private List<Ingredient> ingredients;

    public PostVo() {
    }

    public PostVo(Post post, List<Measure> measures) {
        this.post = post;
        this.measures = measures;
    }
}
