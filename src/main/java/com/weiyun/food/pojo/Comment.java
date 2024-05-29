package com.weiyun.food.pojo;

import com.alibaba.fastjson.JSON;
import com.google.gson.JsonObject;
import lombok.Data;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-10-23 17:22
 **/
@Data
public class Comment {
    private Integer id;
    private Integer userId;
    private String username;
    private String nickname;
    private Integer postId;
    private String content;
    private Integer parentId;
    private Date createTime;
}
