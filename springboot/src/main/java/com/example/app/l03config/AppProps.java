package com.example.app.l03config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 【第 3 课】批量读取配置文件
 *
 * application.yml 里 app: 开头的一组配置 → 一次性映射到这个类的字段
 * （@ConfigurationProperties 前缀 = "app"）
 *
 * 单个值用 @Value 就够了（见 ConfigController），一组配置用这个
 */
@Component
@ConfigurationProperties(prefix = "app")
public class AppProps {
    private String name;
    private String version;
    private String uploadDir;   // yml 里的 upload-dir 自动对应 uploadDir（驼峰规则）

    // @ConfigurationProperties 需要 setter（Spring 反射调用赋值）
    public void setName(String name) { this.name = name; }
    public void setVersion(String version) { this.version = version; }
    public void setUploadDir(String uploadDir) { this.uploadDir = uploadDir; }

    public String getName() { return name; }
    public String getVersion() { return version; }
    public String getUploadDir() { return uploadDir; }
}
