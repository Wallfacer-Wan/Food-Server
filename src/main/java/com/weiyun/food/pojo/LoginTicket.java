package com.weiyun.food.pojo;

import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * @Author:wzr
 * @Description:TODO
 * @Create:2023/10/24 - 9:26
 * @Version:v1.0
 */
@Data
@ToString
public class LoginTicket {
    private int userId;
    private String ticket;
    private int status;
    private Date expired;

}
