package database.mybatis.cache;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.InputStream;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database\mybatis\basic\*.java database\mybatis\cache\*.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-simple\2.0.9\slf4j-simple-2.0.9.jar" database.mybatis.cache.CacheDemo
 *
 * debug：
 * java "-Dorg.slf4j.simpleLogger.defaultLogLevel=debug" "-Dorg.slf4j.simpleLogger.showDateTime=false" -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-simple\2.0.9\slf4j-simple-2.0.9.jar" database.mybatis.cache.CacheDemo
 */

/**
 * MyBatis 缓存 —— 一级 / 二级
 *
 * 一级缓存（SqlSession 级）：
 *   同一个 session 里查同一条 SQL，第二次直接走缓存，不再发 SQL。
 *   默认开启，无需配置。session 关闭即失效。
 *
 *   演示：session 里查 2 次 selectAll → SQL 日志只有 1 次 "Preparing: SELECT..."
 *
 * 二级缓存（namespace 级）：
 *   一级缓存随 session 关闭而消失。要跨 session 共享，就得开二级缓存。
 *   在 Mapper XML 里加 <cache/> 开启。session 关了缓存还在，
 *   下一个 session 再查同样的 SQL，走二级缓存，也不发 SQL。
 *
 *   演示：
 *     session1 查 selectAll → 1 次 Preparing
 *     session1 关闭
 *     session2 查 selectAll → 0 次 Preparing（走二级缓存）
 *
 * 注意：二级缓存只在"查询"时生效；这个 mapper 只要有增删改，二级缓存就被清掉。
 */
public class CacheDemo {

    public static void main(String[] args) throws Exception {
        String config = "database/mybatis/cache/mybatis-config.xml";
        InputStream in = Resources.getResourceAsStream(config);
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(in);

        System.out.println("========== 一级缓存演示（同一个 session 查 2 次） ==========");
        System.out.println("↓ 下面 SQL 日志里 Preparing 只应出现 1 次（第 2 次走缓存）\n");
        try (SqlSession session = factory.openSession()) {
            StudentMapper mapper = session.getMapper(StudentMapper.class);
            System.out.println("--- 第 1 次查询 ---");
            mapper.selectAll();
            System.out.println("--- 第 2 次查询（应走一级缓存） ---");
            mapper.selectAll();
        }

        System.out.println("\n========== 二级缓存演示（跨 session） ==========");
        System.out.println("↓ session1 查完关闭，session2 再查，Preparing 应不再出现\n");
        // session1
        try (SqlSession s1 = factory.openSession()) {
            s1.getMapper(StudentMapper.class).selectAll();
        }
        // s1 已关闭，一级缓存没了。但二级缓存（<cache/>）还在
        // session2
        try (SqlSession s2 = factory.openSession()) {
            System.out.println("--- session2 查询（应走二级缓存，不再发 SQL） ---");
            s2.getMapper(StudentMapper.class).selectAll();
        }

        System.out.println("\n完成");
    }
}
