package database.mybatis.cache;

import database.mybatis.basic.Student;

import java.util.List;

/**
 * 缓存演示用的 Mapper
 *
 * 就一个查询：selectAll。
 * 反复调它，看 SQL 日志里"Preparing"出现几次，就知道几次走了缓存。
 */
public interface StudentMapper {

    List<Student> selectAll();
}
