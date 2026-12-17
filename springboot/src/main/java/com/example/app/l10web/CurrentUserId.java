package com.example.app.l10web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 【第 10 课·补充】自定义参数注解 @CurrentUserId
 *
 * 目标：Controller 方法上直接写 `@CurrentUserId Long userId`，
 * 框架自动把"当前登录用户"塞进来，不用每个接口手写 request.getHeader(...)
 *
 * 它本身什么都不做——真正的活由 CurrentUserIdArgumentResolver 干，
 * WebConfig.addArgumentResolvers 里注册（参数解析三件套：注解 + 解析器 + 注册）
 */
@Target(ElementType.PARAMETER)                 // 只能标在方法参数上
@Retention(RetentionPolicy.RUNTIME)            // 运行时可读（Spring 靠反射读它）
public @interface CurrentUserId {
}
