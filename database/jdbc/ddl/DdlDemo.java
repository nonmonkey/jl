package database.jdbc.ddl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * JDBC 第 6 课 —— DDL（建表 / 删表 / 加字段）
 *
 * 三种执行方法回顾：
 * - executeQuery()  → SELECT，返回 ResultSet
 * - executeUpdate() → INSERT/UPDATE/DELETE，返回 int
 * - execute()       → DDL（CREATE/DROP/ALTER），返回 boolean
 *
 * DDL 特点：
 * - 不能带 ? 占位符，只能拼字符串
 * - 执行后立即生效（自动提交），不能用事务回滚
 * - 所以学习时操作一张专门的测试表，别动重要的表
 */
public class DdlDemo {

    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // ========== 1. 删表（存在才删，不存在不报错） ==========
            stmt.execute("DROP TABLE IF EXISTS ddl_demo");
            System.out.println("[1] 删表完成");

            // ========== 2. 建表 ==========
            stmt.execute("""
                    CREATE TABLE ddl_demo (
                        id    INT PRIMARY KEY AUTO_INCREMENT,
                        name  VARCHAR(50) NOT NULL,
                        age   INT
                    )
                    """);
            System.out.println("[2] 建表完成");

            // ========== 3. 加一个字段（ALTER TABLE） ==========
            stmt.execute("ALTER TABLE ddl_demo ADD score DECIMAL(5,2) DEFAULT 0");
            System.out.println("[3] 加字段完成");

            // ========== 4. 删一个字段（ALTER TABLE DROP） ==========
            stmt.execute("ALTER TABLE ddl_demo DROP COLUMN score");
            System.out.println("[4] 删字段完成");

            // ========== 5. 查看表结构，验证结果 ==========
            try (ResultSet rs = stmt.executeQuery(
                    "DESCRIBE ddl_demo")) {
                System.out.println("--- 最终表结构 ---");
                while (rs.next()) {
                    System.out.printf("%-10s %-20s %-5s%n",
                            rs.getString(1),  // Field
                            rs.getString(2),  // Type
                            rs.getString(3)); // Null
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
