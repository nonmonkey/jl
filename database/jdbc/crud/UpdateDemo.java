package database.jdbc.crud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * JDBC 第 2 课 —— 更新数据（UPDATE）
 *
 * 和插入的区别：
 * - INSERT 往表里加新行
 * - UPDATE 改表里已有的行（WHERE 指定改谁）
 *
 * 关键点：
 * - executeUpdate() 返回影响行数
 * - 影响行数 = 0 说明 WHERE 没匹配到任何记录，什么都没改
 */
public class UpdateDemo {

    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // ---------- 第 1 步：先看改之前的数据 ----------
            String selectSql = "SELECT * FROM students_jdbc WHERE name = ?";
            PreparedStatement query = conn.prepareStatement(selectSql);
            query.setString(1, "张三");
            ResultSet rs = query.executeQuery();
            System.out.println("--- 改之前 ---");
            while (rs.next()) {
                System.out.printf("id=%d, name=%s, age=%d, score=%s%n",
                        rs.getInt("id"), rs.getString("name"),
                        rs.getInt("age"), rs.getBigDecimal("score"));
            }

            // ---------- 第 2 步：执行 UPDATE ----------
            String updateSql = "UPDATE students_jdbc SET score = ? WHERE name = ?";
            PreparedStatement ps = conn.prepareStatement(updateSql);
            ps.setDouble(1, 99.9);   // 改成 99.9
            ps.setString(2, "张三");  // 改谁

            int rows = ps.executeUpdate();
            System.out.println("影响行数：" + rows);
            if (rows == 0) {
                System.out.println("⚠️ 没有改到任何数据（WHERE 条件没匹配到）");
            }

            // ---------- 第 3 步：再看改之后的数据 ----------
            query.setString(1, "张三");
            rs = query.executeQuery();
            System.out.println("--- 改之后 ---");
            while (rs.next()) {
                System.out.printf("id=%d, name=%s, age=%d, score=%s%n",
                        rs.getInt("id"), rs.getString("name"),
                        rs.getInt("age"), rs.getBigDecimal("score"));
            }

            // ---------- 关闭 ----------
            rs.close();
            query.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
