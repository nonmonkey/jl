package database.jdbc.pool;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\com\alibaba\druid\1.2.20\druid-1.2.20.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar" database\jdbc\pool\PoolDemo.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\com\alibaba\druid\1.2.20\druid-1.2.20.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-simple\2.0.9\slf4j-simple-2.0.9.jar" database.jdbc.pool.PoolDemo
 */

import com.alibaba.druid.pool.DruidDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * JDBC 第 8 课 —— 连接池（Druid）
 *
 * 为什么要连接池？
 * 之前每次都 DriverManager.getConnection()，每条 SQL 都新建一条连接、用完就关。
 * 建连接很贵（TCP 握手 + 认证），高并发下频繁开关连接很慢。
 *
 * 连接池的思路：
 * 启动时先建好一批连接放在"池子"里，要用的时候从池里"借"一条，用完"还"回去。
 * 这样不用反复建/关连接，复用已有的，快很多。
 *
 * 关键区别：
 * - DriverManager.getConnection() → 每次新建真连接
 * - 池.getConnection()            → 从池里借一条（借不到且没满就新建，满了就等）
 * - 池里 conn.close()             → 不是真关闭，是"还回池里"！
 */
public class PoolDemo {

    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        // ========== 第 1 步：创建并配置连接池（整个应用只建一次，通常是单例） ==========
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(URL);
        ds.setUsername(USER);
        ds.setPassword(PASSWORD);
        ds.setDriverClassName("com.mysql.cj.jdbc.Driver");

        // 池的常用参数
        ds.setInitialSize(1);      // 启动时建 1 条
        ds.setMinIdle(1);          // 最少保持 1 条
        ds.setMaxActive(10);       // 最多 10 条
        System.out.println("[1] 连接池创建完成");

        try {
            // ========== 第 2 步：从池里"借"连接（不是新建） ==========
            Connection conn = ds.getConnection();
            System.out.println("[2] 从池里借到连接：" + conn);

            // ========== 第 3 步：正常用它查数据 ==========
            String sql = "SELECT COUNT(*) FROM students_jdbc";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                System.out.println("[3] students_jdbc 总行数：" + rs.getInt(1));
            }

            // ========== 第 4 步：还回去（注意：不是真关闭！） ==========
            // 这里的 close() 实际是把连接"还回池里"，下次还能借到同一条
            conn.close();
            System.out.println("[4] 连接已还回池里");

        } catch (Exception e) {
            e.printStackTrace();
        }

        // ========== 第 5 步：应用关闭时，才真正关闭连接池 ==========
        ds.close();
        System.out.println("[5] 连接池已关闭（这才是真正断开所有连接）");
    }
}
