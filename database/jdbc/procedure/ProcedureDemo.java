package database.jdbc.procedure;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * JDBC 第 7 课 —— 调用存储过程（CallableStatement）
 *
 * 存储过程 = 存进数据库的一段 SQL，起个名字，以后 CALL 名字就能执行。
 *
 * 调用存储过程用 CallableStatement（不是 PreparedStatement）：
 * - Connection.prepareCall("{call 过程名(参数...)}")
 * - IN  参数：setXxx() 赋值（和 PreparedStatement 一样）
 * - OUT 参数：registerOutParameter() 注册，执行后 getXxx() 取值
 *
 * 存储过程里参数三种类型：
 * - IN     输入（你传给过程）
 * - OUT    输出（过程返回给你）
 * - INOUT  输入 + 输出
 */
public class ProcedureDemo {

    static final String URL = "jdbc:mysql://localhost:3306/learn_sql"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Root123456";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {

            // ========== 第 0 步：先建一个存储过程（学习用，跑一次即可） ==========
            // 功能：传入性别，统计该性别学生的人数，用 OUT 参数返回
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("DROP PROCEDURE IF EXISTS count_by_gender");
                stmt.execute("""
                        CREATE PROCEDURE count_by_gender(IN g VARCHAR(50), OUT total INT)
                        BEGIN
                            SELECT COUNT(*) INTO total FROM students_jdbc WHERE name LIKE CONCAT('%', g, '%');
                        END
                        """);
                System.out.println("[0] 存储过程建好了");
            }

            // ========== 第 1 步：调用存储过程 ==========
            // {call 过程名(?)} 里的 ? 是占位符
            // 这里有一个 IN 参数（g）和一个 OUT 参数（total）
            String sql = "{call count_by_gender(?, ?)}";
            try (CallableStatement cs = conn.prepareCall(sql)) {

                // IN 参数：正常赋值（第 1 个 ?）
                cs.setString(1, "事务");

                // OUT 参数：先注册"第 2 个 ? 是输出参数，类型是 INT"
                // 注意：registerOutParameter 要在 execute 之前调用
                cs.registerOutParameter(2, java.sql.Types.INTEGER);

                // 执行（存储过程用 execute() 或 executeUpdate() 都行）
                cs.execute();

                // 执行后，才能取出 OUT 参数的值
                int total = cs.getInt(2);
                System.out.println("[1] 调用完成，name 含'事务'的学生人数：" + total);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
