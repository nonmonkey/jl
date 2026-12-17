package com.example.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 【第 0 课】启动类 —— 整个应用的入口
 *
 * @SpringBootApplication 是一个"三合一"注解（你学过注解，这里就是注解的实战）：
 *   @SpringBootTest        → 配合测试（SpringBootTest 不含，实际是下面两个+一个）
 *   @SpringBootConfiguration → 声明这是一个配置类
 *   @EnableAutoConfiguration → 自动配置：根据 pom 里的依赖，自动创建 Tomcat、
 *                               DispatcherServlet、JSON 转换器等上百个 Bean
 *   @ComponentScan         → 扫描本包及子包下所有 @Component/@Service/@RestController...
 *
 * 这正好接上你学过的注解+反射：
 *   启动时 Spring 扫描所有类 → 反射读取注解 → 按注解注册路由/Bean
 *   （和你写的 RequestMapping_.java / DispatcherServlet 是同一套原理！）
 */
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        // 启动后访问：http://localhost:9030/hello
    }
}
