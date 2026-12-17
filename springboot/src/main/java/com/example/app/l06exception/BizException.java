package com.example.app.l06exception;

/**
 * 【第 6 课】业务异常：代码里 throw new BizException(...) 就够了，
 * 不用每个方法 try-catch —— 全局异常处理器会兜底
 */
public class BizException extends RuntimeException {
    private final int code;

    public BizException(String msg) {
        this(500, msg);
    }

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    public int getCode() { return code; }
}
