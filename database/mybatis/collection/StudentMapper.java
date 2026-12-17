package database.mybatis.collection;

import java.util.List;

/**
 * 一对多查询：查所有班级，每个班级带出它的所有学生
 */
public interface StudentMapper {

    List<ClassWithStudents> selectClassWithStudents();
}
