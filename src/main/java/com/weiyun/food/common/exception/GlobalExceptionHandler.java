package com.weiyun.food.common.exception;

import com.weiyun.food.common.response.RespBean;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：统一所有 Controller 的错误响应格式，并记录日志。
 * 这是原项目完全缺失的一环。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public RespBean<Void> handleBiz(BizException e) {
        log.warn("业务异常: {}", e.getMessage());
        return RespBean.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public RespBean<Void> handleValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        return RespBean.error(400, msg);
    }

    @ExceptionHandler({BindException.class, ConstraintViolationException.class})
    public RespBean<Void> handleBind(Exception e) {
        return RespBean.error(400, "参数校验失败: " + e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public RespBean<Void> handleUnexpected(Exception e) {
        log.error("未预期异常", e);
        return RespBean.error(500, "服务器内部错误");
    }
}
