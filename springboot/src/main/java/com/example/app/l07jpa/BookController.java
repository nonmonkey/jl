package com.example.app.l07jpa;

import com.example.app.l06exception.BizException;
import com.example.app.l06exception.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 【第 7 课】数据库 CRUD 接口（H2 内存库，重启后数据清空）
 *
 * H2 控制台（可视化看表）：启动后访问 http://localhost:9030/h2-console
 *   JDBC URL: jdbc:h2:mem:testdb   用户名 sa   密码空
 *
 * 测试：
 *   curl -X POST http://localhost:9030/books -H "Content-Type: application/json" -d "{\"title\":\"Java 入门\",\"price\":59.9}"
 *   curl http://localhost:9030/books
 *   curl http://localhost:9030/books/search?keyword=Java
 */
@RestController
@RequestMapping("/books")
public class BookController {

    private final BookRepository repo;

    public BookController(BookRepository repo) {
        this.repo = repo;   // Repository 也是 Bean，构造器注入
    }

    /**
     * curl.exe -X POST http://localhost:9030/books -H "Content-Type: application/json" -d '{\"title\":\"时间简史\",\"price\":18}'
     * @param book
     * @return
     */
    @PostMapping
    public Result<Book> add(@RequestBody Book book) {
        return Result.ok(repo.save(book));      // INSERT
    }

    /**
     * curl.exe http://localhost:9030/books
     * @return
     */
    @GetMapping
    public Result<List<Book>> list() {
        return Result.ok(repo.findAll());       // SELECT *
    }

    @GetMapping("/{id}")
    public Result<Book> get(@PathVariable Long id) {
        // orElseThrow：Optional 你刚学过，接上了！
        return Result.ok(repo.findById(id)
                .orElseThrow(() -> new BizException(404, "书不存在: " + id)));
    }

    @GetMapping("/search")
    public Result<List<Book>> search(@RequestParam String keyword) {
        return Result.ok(repo.findByTitleLike("%" + keyword + "%"));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);                    // DELETE
        return Result.ok(null);
    }
}
