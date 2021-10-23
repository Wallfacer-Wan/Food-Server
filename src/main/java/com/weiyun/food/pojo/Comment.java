package com.weiyun.food.pojo;

import lombok.Data;

/**
 * @Description:
 * @Author: July
 * @Date: 2021-10-23 17:22
 **/
@Data
public class Comment {
    private Integer id;
    private Integer userId;
    private String nickname;
    private Integer postId;
    private String content;
    private Integer parentId;
}
