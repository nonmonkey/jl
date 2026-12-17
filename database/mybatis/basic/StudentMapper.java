package database.mybatis.basic;

import java.util.List;

/**
 * Mapper 接口 —— 只声明方法，不写实现
 *
 * 每个方法对应 XML 里的一条 SQL，靠"接口全名 + 方法名"绑定：
 *   database.mybatis.StudentMapper.selectAll  →  XML 里 id="selectAll" 的 <select>
 *
 * MyBatis 运行时通过动态代理自动生成这个接口的实现类，
 * 所以这里只需要写接口，不需要写 class 实现。
 */
public interface StudentMapper {

    // 查询所有，对应 XML 里的 <select id="selectAll">
    List<Student> selectAll();

    // 按 id 查询，对应 <select id="selectById">，#{id} 是参数
    Student selectById(int id);

    // 插入，对应 <insert id="insert">
    int insert(Student student);
}
