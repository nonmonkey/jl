package com.example.app.l05validation;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 【第 5 课】@Valid 触发校验
 *
 * @Valid + @RequestBody → 校验失败抛 MethodArgumentNotValidException
 *   → 被第 6 课的全局异常处理器捕获，返回友好的错误 JSON
 *
 * 测试（故意传错数据）：
 *   curl -X POST http://localhost:9030/valid/users -H "Content-Type: application/json" -d "{\"name\":\"a\",\"age\":-5}"
 */
@RestController
public class ValidController {

    /**
     * curl.exe -X POST http://localhost:9030/valid/users -H "Content-Type: application/json" -d '{\"name\":\"张三\",\"age\":18,\"email\":\"a@b.com\"}'
     */
    @PostMapping("/valid/users")
    public String create(@Valid @RequestBody UserCreateReq req) {
        return "校验通过：" + req.getName();
    }

    // 单个参数也能校验：方法上加 @Validated，参数直接写约束注解
    // 失败抛 ConstraintViolationException（全局处理器里也处理了）
    @org.springframework.validation.annotation.Validated
    @PostMapping("/valid/age")
    public String age(@RequestParam @jakarta.validation.constraints.Min(18) int age) {
        return "age=" + age;
    }
}
