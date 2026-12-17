package com.example.app.l08transaction;

import com.example.app.l07jpa.Book;
import com.example.app.l07jpa.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 【第 8 课】@Transactional 事务
 *
 * 场景：批量入库，中途出错时前面的插入要全部回滚（要么全成功，要么全不动）
 *
 * 原理（还是注解+反射/代理）：
 *   Spring 发现方法上有 @Transactional → 给 BookTxService 生成代理对象
 *   调用时：代理先 BEGIN → 执行方法 → 正常 COMMIT / 抛异常 ROLLBACK
 *
 * 默认规则：抛 RuntimeException 才回滚；checked 异常默认不回滚（可 rollbackFor 指定）
 */
@Service
public class BookTxService {

    private final BookRepository repo;

    public BookTxService(BookRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void batchAdd() {
        repo.save(new Book("第一本", 10.0));    // 成功插入
        repo.save(new Book("第二本", 20.0));    // 成功插入
        repo.save(new Book(null, 30.0));        // title 非空约束 → 抛异常！
        // 抛异常 → 前两本全部回滚 → 用 /books 查不到任何一本
    }

    public void batchAddNoTx() {
        repo.save(new Book("无事务A", 10.0));   // 没有 @Transactional
        repo.save(new Book(null, 20.0));        // 出错时，A 已经留库里了！
    }
}
