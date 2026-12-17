package com.example.app.l06exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 【第 6 课】全局异常处理器
 *
 * @RestControllerAdvice：拦截所有 Controller 抛出的异常（原理是 AOP/拦截器链），
 * 按 @ExceptionHandler 声明的异常类型分发到对应方法。
 *
 * 效果：Controller 里放心 throw，错误 JSON 统一在这里生成
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 自己抛的业务异常
    @ExceptionHandler(BizException.class)
    public Result<Void> biz(BizException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    // @Valid 校验 @RequestBody 失败
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> valid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return Result.fail(400, "参数错误：" + msg);
    }

    // 单个参数校验失败（第 5 课 /valid/age）
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> constraint(ConstraintViolationException e) {
        return Result.fail(400, "参数错误：" + e.getMessage());
    }

    // JSON 格式错误（发来的 body 不是合法 JSON）
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> badJson(HttpMessageNotReadableException e) {
        return Result.fail(400, "JSON 格式不对");
    }

    // 兜底：所有没被上面捕获的异常
    @ExceptionHandler(Exception.class)
    public Result<Void> other(Exception e) {
        return Result.fail(500, "服务器内部错误：" + e.getMessage());
    }
}
