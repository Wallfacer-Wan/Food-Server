package com.weiyun.food.pojo;


import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class CommentVos implements Serializable {
    private Integer id;
    private Integer userId;
    private String username;
    private String nickname;
    private Integer postId;
    private String content;
    private Integer parentId;
    private Date createTime;
    private Post posts;
}
