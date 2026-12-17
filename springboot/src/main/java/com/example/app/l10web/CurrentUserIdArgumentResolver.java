package com.example.app.l10web;

import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 【第 10 课·补充】参数解析器：遇到标了 @CurrentUserId 的 Long 参数，自动注入用户 ID
 *
 * Spring MVC 调 Controller 前，会挨个问注册的解析器：
 *   supportsParameter() → "这个参数你能处理吗？"
 *   resolveArgument()   → "能处理就把值造出来给我"
 *
 * 真实项目：从 Header 里的 Token 解出用户 ID（配合第 10 课的拦截器先验 Token）
 * 这里为了演示：固定返回 1L（模拟"永远有个叫 1 的用户登录了"）
 */
public class CurrentUserIdArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        // 条件：参数上有 @CurrentUserId 注解，且类型是 Long
        return parameter.hasParameterAnnotation(CurrentUserId.class)
                && Long.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mav,
                                  NativeWebRequest request, WebDataBinderFactory factory) {
        // TODO 学习进度到鉴权时，这里换成：从请求头 Token 里解析真实用户
        return 123454321L;
    }
}
