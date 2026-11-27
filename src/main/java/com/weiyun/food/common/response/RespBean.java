package com.weiyun.food.common.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应封装。
 *
 * @param <T> 业务数据类型
 */
@Data
public class RespBean<T> implements Serializable {

    private int code;
    private String message;
    private T data;

    public RespBean() {
    }

    public RespBean(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> RespBean<T> ok(T data) {
        return new RespBean<>(200, "success", data);
    }

    public static <T> RespBean<T> ok() {
        return ok(null);
    }

    public static <T> RespBean<T> error(int code, String message) {
        return new RespBean<>(code, message, null);
    }

    public static <T> RespBean<T> error(String message) {
        return error(500, message);
    }
}
