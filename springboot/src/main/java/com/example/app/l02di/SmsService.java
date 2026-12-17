package com.example.app.l02di;

/** 接口：定义"发短信"这件事（面向接口编程，实现可替换） */
public interface SmsService {
    String send(String phone);
}
