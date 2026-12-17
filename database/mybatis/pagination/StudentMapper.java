package database.mybatis.pagination;

import database.mybatis.basic.Student;
import database.mybatis.dynamic.SearchCriteria;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 分页查询的 Mapper 接口
 *
 * 分页的核心：LIMIT offset, size
 * - size   = 每页几条（pageSize）
 * - offset = 跳过前面多少条 = (当前页 - 1) * pageSize
 *
 * 第 1 页：LIMIT 0, 10   （跳过 0 条，取 10 条）
 * 第 2 页：LIMIT 10, 10  （跳过 10 条，取 10 条）
 * 第 3 页：LIMIT 20, 10  （跳过 20 条，取 10 条）
 */
public interface StudentMapper {

    // 分页 + 动态条件查询
    // @Param 给每个参数起名，XML 里就能用 c.name、offset、size 引用
    List<Student> searchPage(@Param("c") SearchCriteria c,
                             @Param("offset") int offset,
                             @Param("size") int size);

    // 查总数：算"一共多少页"要用（总数 / 每页大小）
    int count(@Param("c") SearchCriteria c);
}
