package database.mybatis.collection;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.InputStream;
import java.util.List;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database\mybatis\basic\*.java database\mybatis\collection\*.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database.mybatis.collection.CollectionDemo
 */

/**
 * MyBatis collection —— 一对多
 *
 * 查每个班级，带出该班所有学生（一个班级对象里嵌套一个 Student 的 List）。
 * 和上一个模块 association（一对一）正好成对。
 */
public class CollectionDemo {

    public static void main(String[] args) throws Exception {
        String config = "database/mybatis/collection/mybatis-config.xml";
        InputStream in = Resources.getResourceAsStream(config);
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(in);

        try (SqlSession session = factory.openSession()) {
            StudentMapper mapper = session.getMapper(StudentMapper.class);

            List<ClassWithStudents> list = mapper.selectClassWithStudents();
            System.out.println("--- 每个班级 + 该班所有学生 ---");
            list.forEach(c -> {
                System.out.println("    " + c.getClassName() + "（id=" + c.getId() + "）:");
                c.getStudents().forEach(s -> System.out.println("        " + s));
            });
        }

        System.out.println("\n完成");
    }
}
