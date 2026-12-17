package com.example.app.l01hello;

import org.springframework.core.annotation.AliasFor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 【第 1 课】REST 入门：第一个接口
 *
 * ================ @RestController ================
 * 它本身是个"空壳"注解，真正的功能来自它内部贴的两个元注解（注解套娃）：
 *
 *   @Controller
 *     ① 内含 @Component → 被启动时的包扫描发现，注册成 Bean（放进容器）
 *     ② 被 Spring MVC 识别为"控制器"：它的方法可能对应 URL
 *
 *   @ResponseBody
 *     方法返回值不作为"页面名"去渲染视图，而是直接写进 HTTP 响应体：
 *       返回 String  → 原样作为文本输出（Content-Type: text/plain）
 *       返回 对象    → 交给 Jackson 序列化成 JSON（Content-Type: application/json）
 *     如果类上只贴 @Controller 不贴 @ResponseBody，返回 "hello" 会被当成
 *     去找 hello.html 页面 → 报错 500（老式写法才需要 Thymeleaf 那套）
 *
 * ================ @GetMapping("/hello") ================
 * = @RequestMapping(value="/hello", method= RequestMethod.GET) 的快捷版
 *
 *   启动时做的事（对应你手写的 DispatcherServlet）：
 *   扫描到方法上有它 → 读出 value="/hello"、method=GET
 *   → 登记进路由表 handlerMapping：("GET /hello") → 这个 Method
 *   请求到达时：按 "路径+方法" 查表 → method.invoke(bean) → 返回值写出
 *
 *   注解里的 value/path 两个属性能互相通用，靠的是 @AliasFor（别名机制），
 *   所以这三种写法等价：
 *     @GetMapping("/hello")
 *     @GetMapping(value = "/hello")
 *     @GetMapping(path = "/hello")
 *   同族注解：@PostMapping @PutMapping @DeleteMapping @PatchMapping
 *
 * 测试：浏览器或 curl 访问  http://localhost:9030/hello
 */
@RestController
public class HelloController {

    // 返回 String：因为 @ResponseBody，直接原样写进响应体（不转 JSON、不找页面）
    @GetMapping("/hello")
    public String hello() {
        return "Hello Spring Boot！";
    }

    // 返回对象：Jackson 反射读它的字段（name/age）→ 序列化成 {"name":"张三","age":18}
    @GetMapping("/hello-json")
    public UserJson helloJson() {
        return new UserJson("张三", 18);
    }

    // record：Java 16+ 的不可变数据类，字段名就是 JSON 的 key
    public record UserJson(String name, int age) {}
}
