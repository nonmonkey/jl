package database.mybatis.resultmap;

import java.util.List;

/**
 * resultMap 多表关联查询
 *
 * 一条 JOIN SQL 查出学生 + 班级，映射成 StudentDetail（学生嵌套一个班级对象）。
 */
public interface StudentMapper {

    // JOIN 查询：学生 + 班级
    List<StudentDetail> selectStudentWithClass();
}
