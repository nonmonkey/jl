package database.jdbc.transaction;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

/**
 * JDBC 第 5 课 —— 事务（Transaction）
 *
 * 事务 = 一组操作要么全部成功，要么全部失败（回滚）。
 *
 * 典型场景：转账。A 扣 100，B 加 100。
 * - 如果 A 扣了，B 加之前程序崩了 → 钱凭空消失（脏数据）
 * - 用事务：任何一步失败，整体回滚，A 也没扣，钱不会丢
 *
 * Java 里怎么开事务：
 * 1. conn.setAutoCommit(false)  —— 关闭自动提交，之后所有操作都算一个事务
 * 2. 全部成功 → conn.commit()     —— 提交，数据真正落库
 * 3. 任何异常 → conn.rollback()   —— 回滚，刚才的操作全部撤销
 */
public class TransactionDemo {

    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // ========== 第 1 步：关闭自动提交，事务开始 ==========
            // 默认 autocommit=true：每条 SQL 执行完立刻提交，单条 SQL 自己就是一个事务
            // 设成 false 后，多条 SQL 绑定在一起，等我们手动 commit
            conn.setAutoCommit(false);
            System.out.println("[1] 事务开始（autocommit=false）");

            // ========== 第 2 步：事务内的操作 ==========
            // 模拟"批量写入"：先插 2 条，然后模拟一个业务错误
            String sql = "INSERT INTO students_jdbc (name, age, score) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, "事务测试A");
            ps.setInt(2, 20);
            ps.setDouble(3, 60);
            ps.executeUpdate();
            System.out.println("[2] 已执行第 1 条 INSERT（还没提交）");

            ps.setString(1, "事务测试B");
            ps.setInt(2, 21);
            ps.setDouble(3, 70);
            ps.executeUpdate();
            System.out.println("[2] 已执行第 2 条 INSERT（还没提交）");

            // 模拟业务出错（比如：余额不足、库存不够、参数校验失败）
            throw new RuntimeException("模拟业务错误");

            // 正常场景：走到这里才提交
//            conn.commit();
            // System.out.println("[3] 提交成功");

        } catch (Exception e) {
            // ========== 第 3 步：出错了，回滚 ==========
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("[3] 已回滚，刚才的 2 条 INSERT 全部撤销");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            // ========== 第 4 步：必须关闭连接 ==========
            if (conn != null) {
                try {
                    conn.close();
                    System.out.println("[4] 连接已关闭");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        // ========== 验证：查一下，事务测试的数据应该不存在 ==========
        verifyRollback();
    }

    static void verifyRollback() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM students_jdbc WHERE name LIKE '事务测试%'");
             ResultSet rs = ps.executeQuery()) {

            // 打印列名
            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();
            System.out.println("--- 列名 ---");
            for (int i = 1; i <= cols; i++) {
                System.out.print(meta.getColumnName(i) + "\t");
            }
            System.out.println();

            // 打印每一行的值
            System.out.println("--- 数据 ---");
            while (rs.next()) {
                for (int i = 1; i <= cols; i++) {
                    System.out.print(rs.getObject(i) + "\t");
                }
                System.out.println();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
