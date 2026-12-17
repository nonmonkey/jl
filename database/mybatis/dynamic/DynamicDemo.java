package database.mybatis.dynamic;

import database.mybatis.basic.Student;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database\mybatis\basic\*.java database\mybatis\dynamic\*.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database.mybatis.dynamic.DynamicDemo
 */

/**
 * MyBatis 动态 SQL —— 条件拼接
 *
 * 动态 SQL = SQL 不是写死的，根据传入条件"有什么拼什么"。
 *
 * 实际项目里搜索功能全靠它：
 *   用户只输名字 → 只按名字查
 *   用户输名字+分数 → 按名字和分数一起查
 *   什么都不输   → 查全部
 * 同一条 SQL 应对所有情况，不用为每种组合写一条。
 */
public class DynamicDemo {

    public static void main(String[] args) throws Exception {
        // 建工厂（读配置）
        String config = "database/mybatis/dynamic/mybatis-config.xml";
        InputStream in = Resources.getResourceAsStream(config);
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(in);

        try (SqlSession session = factory.openSession()) {
            StudentMapper mapper = session.getMapper(StudentMapper.class);

            // ========== 场景 1：什么都不传 → 查全部 ==========
            SearchCriteria c1 = new SearchCriteria();
            System.out.println("--- 场景1：无条件（查全部） ---");
            mapper.search(c1).forEach(System.out::println);

            // ========== 场景 2：只传名字 → 只按名字模糊查 ==========
            SearchCriteria c2 = new SearchCriteria();
            c2.setName("事务");
            System.out.println("\n--- 场景2：name 含'事务' ---");
            mapper.search(c2).forEach(System.out::println);

            // ========== 场景 3：只传分数下限 ==========
            SearchCriteria c3 = new SearchCriteria();
            c3.setMinScore(70.0);
            System.out.println("\n--- 场景3：score >= 70 ---");
            mapper.search(c3).forEach(System.out::println);

            // ========== 场景 4：传多个条件 → 一起拼 ==========
            SearchCriteria c4 = new SearchCriteria();
            c4.setName("MyBatis");
            c4.setMinScore(88.0);
            System.out.println("\n--- 场景4：name 含'MyBatis' 且 score >= 88 ---");
            mapper.search(c4).forEach(System.out::println);

            // ========== 场景 5：批量按 id 查（<foreach> 拼 IN） ==========
            List<Integer> ids = Arrays.asList(33, 34, 35);
            System.out.println("\n--- 场景5：查 id 在 " + ids + " 的记录 ---");
            mapper.selectByIds(ids).forEach(System.out::println);
        }

        System.out.println("\n完成");
    }
}
