package com.example.app.l03config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 【第 3 课】配置文件演示
 *
 * @Value          → 读单个配置项
 * AppProps        → 批量读一组（见 AppProps 类）
 * profile         → 启动时 --spring.profiles.active=prod 切换 application-prod.yml
 */
@RestController
public class ConfigController {

    // 读单个值：${key:默认值}
    @Value("${server.port}")
    private String port;

    private final AppProps appProps;   // 构造器注入第 3 课的配置类

    public ConfigController(AppProps appProps) {
        this.appProps = appProps;
    }

    @GetMapping("/config")
    public String config() {
        return "端口=" + port
                + "，项目名=" + appProps.getName()
                + "，版本=" + appProps.getVersion()
                + "，上传目录=" + appProps.getUploadDir();
    }
}
