package database.mybatis.basic;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database\mybatis\basic\*.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database.mybatis.basic.MybatisDemo
 */

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.InputStream;
import java.util.List;

/**
 * MyBatis 入门 —— 增删改查
 *
 * 文件结构（MyBatis 的标准配合方式）：
 * - Student.java          实体类，对应表的一行
 * - StudentMapper.java    接口，声明方法（不写实现）
 * - StudentMapper.xml     真正写 SQL 的地方
 * - mybatis-config.xml    全局配置（数据源 + 注册 mapper）
 * - MybatisDemo.java      入口，本文件
 *
 * 核心流程：
 * 1. 读 mybatis-config.xml，得到 SqlSessionFactory（工厂，整个应用只建一次）
 * 2. 工厂开一个 SqlSession（一次数据库会话，相当于 JDBC 的 Connection）
 * 3. session.getMapper(StudentMapper.class) 拿到接口的"代理实现"
 * 4. 调用接口方法 → MyBatis 找到 XML 里对应 id 的 SQL 去执行
 * 5. 用完关闭 session
 */
public class MybatisDemo {

    public static void main(String[] args) throws Exception {
        // ========== 第 1 步：读全局配置，建工厂 ==========
        String config = "database/mybatis/basic/mybatis-config.xml";
        InputStream in = Resources.getResourceAsStream(config);
        // SqlSessionFactory 是"开 SqlSession 的工厂"，重量级，整个应用建一次即可
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(in);

        // ========== 第 2 步：开一个 SqlSession ==========
        // 默认不开自动提交，要手动 commit
        try (SqlSession session = factory.openSession()) {

            // 拿到 Mapper 接口的代理实现（接口没实现类，MyBatis 动态生成的）
            StudentMapper mapper = session.getMapper(StudentMapper.class);

            // ---------- 查：查询所有 ----------
            List<Student> all = mapper.selectAll();
            System.out.println("--- 查询所有 ---");
            all.forEach(System.out::println);

            // ---------- 查：按 id 查询 ----------
            Student one = mapper.selectById(1);
            System.out.println("--- 按 id=1 查询 ---");
            System.out.println(one);

            // ---------- 增：插入 ----------
            Student newStudent = new Student();
            newStudent.setName("MyBatis学生");
            newStudent.setAge(22);
            newStudent.setScore(88.8);
            int rows = mapper.insert(newStudent);
            System.out.println("--- 插入 --- 影响行数：" + rows);

            // 必须提交！MyBatis 默认不开自动提交
            session.commit();
            // useGeneratedKeys 会把自增 id 回填到这里
            System.out.println("插入后回填的 id：" + newStudent.getId());

        }
        // session 关闭后，连接归还

        System.out.println("完成");
    }
}
