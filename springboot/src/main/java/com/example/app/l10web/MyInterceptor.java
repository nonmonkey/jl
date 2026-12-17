package com.example.app.l10web;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 【第 10 课】拦截器 Interceptor（Spring MVC 的，比 Filter 更懂"Controller"）
 *
 * 三个时机：
 *   preHandle  → Controller 之前；返回 false 则请求被拦下（登录校验就在这做）
 *   postHandle → Controller 之后、响应写出之前
 *   afterCompletion → 整个请求结束后（关资源、清理）
 *
 * 注册在 WebConfig 里（不注册不生效！）
 */
@Component
public class MyInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp,
                             Object handler) {
        System.out.println("[Interceptor] Controller 前：" + req.getRequestURI()
                + "（handler=" + handler.getClass().getSimpleName() + "）");
        // 演示：拦截 /admin 开头的请求
        if (req.getRequestURI().startsWith("/admin")) {
            resp.setStatus(401);
            return false;   // false = 到此为止，不进 Controller
        }
        return true;        // true = 放行
    }

    @Override
    public void postHandle(HttpServletRequest req, HttpServletResponse resp,
                           Object handler, ModelAndView modelAndView) {
        // REST 项目里 modelAndView 恒为 null（没有"视图"这回事，返回值直接转 JSON）
        // 时机：Controller 方法已执行完，但响应还没写回客户端——
        // 想统一改响应内容（比如给页面数据加标记）在这里做
        System.out.println("[Interceptor] Controller 后：" + req.getRequestURI()
                + "，modelAndView=" + modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp,
                                Object handler, Exception ex) {
        System.out.println("[Interceptor] 请求完成：" + req.getRequestURI()
                + (ex != null ? "，异常：" + ex.getMessage() : ""));
    }
}
