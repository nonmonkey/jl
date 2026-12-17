package database.jdbc.batch;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

/**
 * JDBC 第 4 课 —— 批量插入（Batch）
 *
 * 问题：一次插 1000 条数据，逐条 executeUpdate() 要发 1000 次网络请求，很慢。
 * 解决：用 addBatch() 攒起来，最后 executeBatch() 一次性发给数据库，快得多。
 *
 * 对比：
 * - 逐条：1000 次网络往返
 * - 批量：1 次网络往返（驱动内部合并）
 */
public class BatchInsertDemo {

    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&rewriteBatchedStatements=true";  // 这个参数必须加！否则批量没效果
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            String sql = "INSERT INTO students_jdbc (name, age, score) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            // 攒 100 条到批次里
            int total = 100;
            for (int i = 1; i <= total; i++) {
                ps.setString(1, "批量学生" + i);
                ps.setInt(2, 18 + (i % 10));       // 18~27
                ps.setDouble(3, 60 + i % 41);       // 60~100
                ps.addBatch();  // 攒起来，还没发
            }

            // 一次性全部执行
            long start = System.currentTimeMillis();
            int[] results = ps.executeBatch();
            long cost = System.currentTimeMillis() - start;

            System.out.println("批量插入 " + total + " 条，耗时 " + cost + " ms");
            System.out.println("返回结果数组长度：" + results.length);

            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
