package com.example.app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 【第 11 课】单元/集成测试
 *
 * @SpringBootTest        → 启动整个应用上下文（真的创建所有 Bean）
 * @AutoConfigureMockMvc  → 注入 MockMvc：不发真 HTTP 请求，直接"假装"访问接口
 *
 * 运行：mvn test
 */
@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
        // 能跑到这里 = 整个 Spring 应用启动成功（最重要的冒烟测试）
    }

    @Test
    void helloReturnsText() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Spring Boot！"));
    }

    @Test
    void validationRejectsBadInput() throws Exception {
        // 故意传非法数据 → 期望 400 + 统一错误格式
        mockMvc.perform(post("/valid/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"a\",\"age\":-5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void bookCrudWorks() throws Exception {
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"测试书\",\"price\":9.9}"))
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("测试书"));
    }
}
