package com.example.app.l10web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 【第 10 课·补充】验证 WebConfig 各配置的测试接口（浏览器直接访问即可）
 *
 * 1) /whoami    → 演示 addArgumentResolvers：@CurrentUserId 自动注入用户 ID
 * 2) /price     → 演示 addFormatters：String 参自动转成 Money 类型
 * 3) /big-id    → 演示 extendMessageConverters：Long 序列化成字符串（防前端 JS 精度丢失）
 * 4) /go-hello  → 演示 addViewControllers：不写 Controller 的跳转（访问后重定向到 /hello）
 * 5) /uploads/x → 演示 addResourceHandlers：往项目根目录 uploads/ 扔个文件，
 *                 访问 http://localhost:9030/uploads/文件名 就能打开
 *
 * 注意：/whoami /price /big-id 都会被第 10 课 MyInterceptor 打日志（它们不以 /admin 开头，放行）
 */
@RestController
public class WebDemoController {

    /** 1) @CurrentUserId：没人在 URL 里传 userId，但参数里有值 = 解析器注入的 */
    @GetMapping("/whoami")
    public String whoami(@CurrentUserId Long userId) {
        return "当前用户 ID = " + userId + "（@CurrentUserId 自动注入）";
    }

    /** 2) Money amount：Spring 用注册的转换器把 "12.34" 变成 Money(cents=1234) */
    @GetMapping("/price")
    public String price(@RequestParam Money amount) {
        return "收到金额 " + amount.display() + "（cents=" + amount.cents() + "，addFormatters 自动转的）";
    }

    /**
     * 3) JSON 定制三连测（重启后浏览器直接访问）：
     *  - bigId：Long→String（配前是裸数字 9007199254740993，配后带引号成字符串）
     *  - nowDate：java.util.Date → 受 setDateFormat 影响，输出 "2026-12-03 10:30:00"
     *  - nowLdt：LocalDateTime → ⚠ 不受 setDateFormat 影响（JSR310 走 JavaTimeModule），
     *            仍输出 ISO 格式 —— 想统一它要字段上 @JsonFormat(pattern=...) 或全局配 JavaTimeModule
     */
    @GetMapping("/big-id")
    public Map<String, Object> bigId() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("bigId", 9007199254740993L);
        m.put("nowDate", new Date());
        m.put("nowLdt", LocalDateTime.now());
        return m;
    }
}
