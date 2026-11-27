package com.weiyun.food.common.exception;

import lombok.Getter;

/**
 * 业务异常。用于承载可预期的业务错误（参数非法、资源不存在、状态冲突等）。
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(400, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
