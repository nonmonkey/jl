package com.example.app.l02di;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 【第 2 课·钩子演示】优雅关闭容器，触发所有 Bean 的 @PreDestroy
 *
 * 对比两种停止方式：
 *   stop.bat          → taskkill /F 强杀 → JVM 瞬间死亡 → @PreDestroy 不执行
 *   POST /demo/shutdown → ctx.close() 优雅关闭 → 依次执行所有 Bean 的 @PreDestroy
 *
 * 测试：curl.exe -X POST http://localhost:9030/demo/shutdown
 */
@RestController
public class HookController {

    // ConfigurableApplicationContext 本身就是 Bean（Spring 自己注册的），可直接注入
    private final ConfigurableApplicationContext ctx;

    public HookController(ConfigurableApplicationContext ctx) {
        this.ctx = ctx;
    }

    /**
     * 执行
     * curl.exe -X POST http://localhost:9030/demo/shutdown
     */
    @PostMapping("/demo/shutdown")
    public String shutdown() {
        System.out.println(">>> 收到 /demo/shutdown，200ms 后优雅关闭容器");
        // 延迟一点再 close，让这个接口的响应先返回给客户端
        new Thread(() -> {
            try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            ctx.close();   // ← 触发所有 Bean 的 @PreDestroy，然后 JVM 正常退出
        }).start();
        return "服务器即将关闭";
    }
}
