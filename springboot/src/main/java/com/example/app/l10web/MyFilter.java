package com.example.app.l10web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 【第 10 课】过滤器 Filter（Servlet 标准，不归 Spring 管）
 *
 * 请求处理链：请求 → Filter → 拦截器 Interceptor → Controller
 * Filter 在最外层，连静态资源都会经过；能拿到原始 request/response
 */
@Component   // 加了 @Component 就自动注册生效
public class MyFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {
        String uri = ((HttpServletRequest) request).getRequestURI();
        System.out.println("[Filter] 收到请求: " + uri);
        chain.doFilter(request, response);      // ← 放行，进入下一环
    }
}
