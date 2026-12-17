package database.jdbc.config;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\com\alibaba\druid\1.2.20\druid-1.2.20.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar" database\jdbc\config\ConfigDemo.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\com\alibaba\druid\1.2.20\druid-1.2.20.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-api\2.0.9\slf4j-api-2.0.9.jar;C:\Users\lenovo\.m2\repository\org\slf4j\slf4j-simple\2.0.9\slf4j-simple-2.0.9.jar" database.jdbc.config.ConfigDemo
 */

import com.alibaba.druid.pool.DruidDataSource;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Properties;

/**
 * JDBC 第 9 课 —— 配置外部化（properties 文件）
 *
 * 之前的问题：URL / 用户名 / 密码 / 驱动 全硬编码在 Java 里。
 * - 换个环境（测试库、生产库）就要改代码、重新编译
 * - 密码直接写在代码里，提交到 git 会泄露
 *
 * 解决：把这些配置抽到 .properties 文件里，代码运行时读取。
 * 换环境只改文件，不用改代码。
 *
 * Properties = 键值对（key=value），一行一个，# 是注释
 */
public class ConfigDemo {

    public static void main(String[] args) {
        // ========== 第 1 步：读取 properties 文件 ==========
        Properties props = new Properties();
        try (InputStream in = new FileInputStream("database/jdbc/config/db.properties")) {
            props.load(in);   // 把文件内容读进 props
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // 取配置（getKey 返回 String）
        String url = props.getProperty("jdbc.url");
        String username = props.getProperty("jdbc.username");
        String password = props.getProperty("jdbc.password");
        String driver = props.getProperty("jdbc.driver");

        System.out.println("[1] 读取配置成功");
        System.out.println("    url = " + url);
        System.out.println("    user = " + username);
        System.out.println("    driver = " + driver);
        // 密码不在控制台打印，实际项目更不能把密码打印出来

        // ========== 第 2 步：用配置创建连接池 ==========
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setDriverClassName(driver);
        ds.setInitialSize(1);
        ds.setMaxActive(10);

        // ========== 第 3 步：借连接查数据 ==========
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM students_jdbc");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            System.out.println("[2] 连接成功，students_jdbc 总行数：" + rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }

        ds.close();
        System.out.println("[3] 连接池已关闭");
    }
}
