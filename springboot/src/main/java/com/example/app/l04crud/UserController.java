package com.example.app.l04crud;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 【第 4 课】REST 四种请求方式 + 参数接收方式（内存版 CRUD）
 *
 * GET    /users        查列表      ← @RequestParam（?name=xxx）
 * GET    /users/{id}   查单个      ← @PathVariable（路径参数）
 * POST   /users        新增        ← @RequestBody（JSON 体）
 * PUT    /users/{id}   修改        ← PathVariable + RequestBody
 * DELETE /users/{id}   删除        ← PathVariable
 *
 * 测试命令见 README.md
 */
@RestController
@RequestMapping("/users")           // 类级前缀：本类所有路由都以 /users 开头
public class UserController {

    // 内存存储（第 7 课换成真数据库）
    private final Map<Long, User> db = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    /**
     * 执行
     * curl.exe http://localhost:9030/users
     */
    @GetMapping
    public List<User> list(@RequestParam(required = false) String name) {
        List<User> all = new ArrayList<>(db.values());
        if (name != null) {
            all.removeIf(u -> !name.equals(u.getName()));   // ?name=张三 过滤
        }
        return all;
    }

    @GetMapping("/{id}")
    public User get(@PathVariable Long id) {                // 路径里的 {id} 自动绑定
        return db.get(id);
    }

    /**
     * 执行
     * curl.exe -X POST http://localhost:9030/users -H "Content-Type: application/json" -d '{\"name\":\"张三\",\"age\":18,\"email\":\"a@b.com\"}'
     */
    @PostMapping
    public User create(@RequestBody User user) {            // JSON → User 对象
        System.out.println("[接口] user = " + user.toString());
        user.setId(idGen.getAndIncrement());
        db.put(user.getId(), user);
        return user;
    }

    @PutMapping("/{id}")
    public User update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        db.put(id, user);
        return user;
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {
        db.remove(id);
        return "已删除 " + id;
    }

    @GetMapping("/nt")
    public void nullText() {}
}
