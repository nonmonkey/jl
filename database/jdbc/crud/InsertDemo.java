package database.jdbc.crud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * JDBC 第 1 课 —— 插入数据（INSERT）
 *
 * 连接数据库固定 4 步（每个 JDBC 程序都这样开头）：
 * 1. 加载驱动
 * 2. 获取连接
 * 3. 创建语句
 * 4. 执行 SQL
 * 最后：关闭资源（后开的先关）
 *
 * 运行前：先确保 learn_sql 库里有这张表（Navicat 里执行一次即可）：
 * CREATE TABLE IF NOT EXISTS students_jdbc (
 *     id     INT PRIMARY KEY AUTO_INCREMENT,
 *     name   VARCHAR(50) NOT NULL,
 *     age    INT,
 *     score  DECIMAL(5,2)
 * );
 */
public class InsertDemo {

    // 连接三要素（密码换成你自己的）
    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        try {
            // ========== 第 1 步：加载驱动 ==========
            Class.forName("com.mysql.cj.jdbc.Driver");

            // ========== 第 2 步：获取连接 ==========
            // DriverManager 拿着 URL/用户/密码，和 MySQL 建立一条连接
            // 可以理解为：在 Java 程序和数据库之间拉了一根电话线
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[1] 连接数据库成功");

            // ========== 第 3、4 步：创建语句 + 执行 SQL ==========
            // 用 PreparedStatement，? 是占位符，执行前单独赋值
            String sql = "INSERT INTO students_jdbc (name, age, score) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            // 给 3 个 ? 按顺序赋值（下标从 1 开始）
            ps.setString(1, "张三");
            ps.setInt(2, 18);
            ps.setDouble(3, 85.5);

            // executeUpdate() 执行增删改，返回"影响了多少行"
            int rows = ps.executeUpdate();
            System.out.println("[2] 插入成功，影响行数：" + rows);

            // ========== 查一下，验证真的插进去了 ==========
            String checkSql = "SELECT * FROM students_jdbc WHERE name = ?";
            PreparedStatement check = conn.prepareStatement(checkSql);
            check.setString(1, "张三");
            ResultSet rs = check.executeQuery();
            while (rs.next()) {
                System.out.printf("[3] 验证: id=%d, name=%s, age=%d, score=%s%n",
                        rs.getInt("id"),      // 按列名取值（也可以用下标 rs.getInt(1)）
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getBigDecimal("score"));
            }

            // ========== 第 5 步：关闭资源 ==========
            // 顺序：ResultSet -> Statement -> Connection（后开的先关）
            rs.close();
            check.close();
            ps.close();
            conn.close();
            System.out.println("[4] 资源已关闭");

        } catch (Exception e) {
            // 学习阶段先打印看错误，实际项目要正确处理
            e.printStackTrace();
        }
    }
}
