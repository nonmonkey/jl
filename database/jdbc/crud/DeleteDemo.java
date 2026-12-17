package database.jdbc.crud;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * JDBC 第 3 课 —— 删除数据（DELETE）
 *
 * 和更新的区别：
 * - UPDATE 改某几个字段
 * - DELETE 把整行删掉
 *
 * 关键点：
 * - WHERE 是命根子！不带 WHERE 的 DELETE 会删光整张表
 * - executeUpdate() 返回删了几行
 * - 学的时候建议先删一条测试数据，别删重要的
 */
public class DeleteDemo {

    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // 要删的 id，改成你自己表里实际存在的值
            int targetId = 5;

            // ---------- 第 1 步：先看删之前的数据 ----------
            String selectSql = "SELECT * FROM students_jdbc WHERE id = ?";
            PreparedStatement query = conn.prepareStatement(selectSql);
            query.setInt(1, targetId);
            ResultSet rs = query.executeQuery();
            System.out.println("--- 删之前 ---");
            while (rs.next()) {
                System.out.printf("id=%d, name=%s, age=%d, score=%s%n",
                        rs.getInt("id"), rs.getString("name"),
                        rs.getInt("age"), rs.getBigDecimal("score"));
            }

            // ---------- 第 2 步：执行 DELETE ----------
            // 注意 WHERE 一定要带，不然全表清空
            String deleteSql = "DELETE FROM students_jdbc WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(deleteSql);
            ps.setInt(1, targetId);

            int rows = ps.executeUpdate();
            System.out.println("删除行数：" + rows);
            if (rows == 0) {
                System.out.println("⚠️ 没删到数据（没有 id=" + targetId + " 的记录）");
            }

            // ---------- 第 3 步：再查一次，应该查不到了 ----------
            query.setInt(1, targetId);
            rs = query.executeQuery();
            System.out.println("--- 删之后 ---");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("id=%d, name=%s%n",
                        rs.getInt("id"), rs.getString("name"));
            }
            if (!found) {
                System.out.println("（空，id=" + targetId + " 已经没了）");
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
