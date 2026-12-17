package database.mybatis.dynamic;

import database.mybatis.basic.Student;

import java.util.List;

/**
 * 动态 SQL 的 Mapper 接口
 *
 * 动态查询方法 search：参数是一个"条件对象"，里面哪些字段有值就按哪些条件查。
 * 全不传 = 查全部，传了哪个就加哪个条件。
 */
public interface StudentMapper {

    // 动态条件查询：传 SearchCriteria，里面非空的字段才拼进 WHERE
    List<Student> search(SearchCriteria criteria);

    // 批量按 id 查询：用 <foreach> 把 id 列表拼成 IN (1,2,3)
    List<Student> selectByIds(List<Integer> ids);
}
