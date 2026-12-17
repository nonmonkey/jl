package com.example.app.l08transaction;

import com.example.app.l06exception.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 【第 8 课】对比测试：
 *   1. curl http://localhost:9030/tx/with      → 报错，但查 /books 发现什么都没插入（回滚）
 *   2. curl http://localhost:9030/tx/without   → 报错，但查 /books 发现"无事务A"留下了
 *   3. curl http://localhost:9030/books        → 用查询对比两者结果
 */
@RestController
public class TxController {

    private final BookTxService service;

    public TxController(BookTxService service) {
        this.service = service;
    }

    @GetMapping("/tx/with")
    public Result<Void> withTx() {
        service.batchAdd();
        return Result.ok(null);
    }

    @GetMapping("/tx/without")
    public Result<Void> withoutTx() {
        service.batchAddNoTx();
        return Result.ok(null);
    }
}
