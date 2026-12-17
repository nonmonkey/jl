package com.example.app.l10web;

/**
 * 【第 10 课·补充】自定义类型 Money（演示 addFormatters 的转换目标类型）
 *
 * 有了 WebConfig 里注册的 String→Money 转换器，
 * Controller 就能直接写 `Money amount` 收参，Spring 自动转好
 *
 * 用"分"存整数（cents），避免 double 存钱的精度坑（工作项目同理：金额用分或 BigDecimal）
 */
public record Money(long cents) {

    /** 把 "12.34" 或 "12.34元" 解析成 Money（cents=1234）；解析不了就抛，交给第 6 课全局异常处理 */
    public static Money parse(String raw) {
        String s = raw.trim().replace("元", "").replace(",", "");
        return new Money(Math.round(Double.parseDouble(s) * 100));
    }

    public String display() {
        return cents / 100 + "." + String.format("%02d", Math.abs(cents % 100)) + "元";
    }
}
