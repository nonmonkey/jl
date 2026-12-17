package database.mybatis.resultmap;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.InputStream;
import java.util.List;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database\mybatis\resultmap\*.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database.mybatis.resultmap.ResultMapDemo
 */

/**
 * MyBatis resultMap —— 多表关联（JOIN）映射成嵌套对象
 *
 * 场景：查学生时，连出他所在的班级名，结果是一个"学生 + 嵌套班级"的对象。
 *
 * 为什么要用 resultMap 而不是 resultType？
 * - resultType 靠列名自动匹配，JOIN 两张表时两表都有 id/name，列名冲突，分不清谁的
 * - resultMap 手动指定每一列填到哪个对象的哪个字段，清晰可控
 */
public class ResultMapDemo {

    public static void main(String[] args) throws Exception {
        String config = "database/mybatis/resultmap/mybatis-config.xml";
        InputStream in = Resources.getResourceAsStream(config);
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(in);

        try (SqlSession session = factory.openSession()) {
            StudentMapper mapper = session.getMapper(StudentMapper.class);

            List<StudentDetail> list = mapper.selectStudentWithClass();
            System.out.println("--- 学生 + 所属班级（JOIN 结果） ---");
            list.forEach(s -> System.out.println("    " + s));
        }

        System.out.println("\n完成");
    }
}
