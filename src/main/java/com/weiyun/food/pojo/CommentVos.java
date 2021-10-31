package com.weiyun.food.pojo;


import lombok.Data;

import java.io.Serializable;
@Data
public class CommentVos implements Serializable {
    private Integer id;
    private Integer userId;
    private String nickname;
    private Integer postId;
    private String content;
    private Integer parentId;
    private Post posts;
}
