package com.example.app.l10web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.TimeZone;

/**
 * 【第 10 课】Web 相关配置：WebMvcConfigurer 常用方法全家桶
 *
 * @Configuration：声明配置类（Spring 反射读注解 → 注册 Bean，注解老朋友）
 * WebMvcConfigurer：改 Spring MVC 配置的口子（不改源码，实现接口就行——接口默认方法空实现，挑要用的重写）
 *
 * 本文件实现：拦截器 / CORS / 静态资源映射 / 页面跳转 / JSON 定制 /
 *            参数解析器 / 类型转换 / 异步超时；路径前缀见注释（会改 URL，默认不开）
 *
 * 测试入口见 WebDemoController 的类注释（/whoami /price /big-id /go-hello /uploads/**）
 *
 * CORS：前后端分离时，前端 http://localhost:3000 调后端 9030 会被浏览器拦，
 * 这里放行后浏览器才允许
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final MyInterceptor myInterceptor;

    public WebConfig(MyInterceptor myInterceptor) {
        this.myInterceptor = myInterceptor;
    }

    // ══════════ 1. 拦截器（鉴权/日志的挂载点）══════════
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(myInterceptor)
                .addPathPatterns("/**")                 // 拦所有路径
                .excludePathPatterns("/hello");         // 但 /hello 不拦
    }

    // ══════════ 2. 跨域 CORS ══════════
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                     // 所有接口允许跨域
                .allowedOriginPatterns("*")            // 允许任意来源（学习用；生产要收紧）
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }

    // ══════════ 3. 静态资源映射：URL ↔ 磁盘目录 ══════════
    // 项目根目录 uploads/ 里的文件 → http://localhost:9030/uploads/文件名 直接访问
    // file: 开头 = 磁盘路径（相对"启动目录"；classpath: 则是 jar 包内资源）
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }

    // ══════════ 4. 免 Controller 的页面跳转 ══════════
    // 老地址搬家/简单重定向，一行搞定，不用写 @GetMapping 方法
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/go-hello", "/hello");   // 访问 /go-hello → 302 到 /hello
    }

    // ══════════ 5. 消息转换器 JSON 定制（Jackson）══════════
    // extend = 在 Boot 已配好的转换器基础上改；两个常用点：
    //   a) 日期统一格式 + 时区（不然 JSON 里是 ISO 格式带 Z）
    //   b) Long → 字符串：JS 数字精度只有 2^53，后端 long 主键直接给前端会丢精度（工作项目必配）
    // 注意：这会让前面课程的接口输出也变（Book 的 id 变字符串、日期变格式）——正是想让你看到的效果
    // 访问 http://localhost:9030/big-id
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        for (HttpMessageConverter<?> c : converters) {
            if (c instanceof MappingJackson2HttpMessageConverter jackson) {
                ObjectMapper mapper = jackson.getObjectMapper();
                // 设置时间
                mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
                mapper.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
                // 设置long为string
                SimpleModule module = new SimpleModule();
                module.addSerializer(Long.class, ToStringSerializer.instance);   // Long 包装类型
                module.addSerializer(Long.TYPE, ToStringSerializer.instance);    // long 基本类型
                mapper.registerModule(module);
            }
        }
    }

    // ══════════ 6. 自定义参数解析器（@CurrentUserId 自动注入）══════════
    // 访问 http://localhost:9030/whoami
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new CurrentUserIdArgumentResolver());
    }

    // ══════════ 7. 类型转换：String → 自定义类型（Money）══════════
    // 有了它，Controller 参数直接写 `Money amount`，Spring 调 parse() 转好
    // 访问 http://localhost:9030/price
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(String.class, Money.class, Money::parse);
    }

    // ══════════ 8. 异步请求超时（SseEmitter / Callable / 异步 Controller）══════════
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        configurer.setDefaultTimeout(60_000L);          // 默认 30 秒没完成就超时
    }

    // ══════════ 9. 全局路径前缀（会改变所有已有 URL，默认注释，动手取消即可体验）══════════
    // 打开后：com.example.app.l10web 包里的接口全部变成 /api/xxx（/whoami → /api/whoami），
    // 第 1~9 课接口不受影响（包不匹配）。真实项目用它给整个后台统一挂 /api
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
         // configurer.addPathPrefix("/api", c -> c.getPackageName().startsWith("com.example.app.l10web"));
    }
}
