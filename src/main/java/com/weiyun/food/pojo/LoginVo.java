package com.weiyun.food.pojo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("登录")
public class LoginVo implements Serializable {
    @ApiModelProperty(value = "accid")
    private String accid;
    @ApiModelProperty(value = "密码")
    private String password;
}
