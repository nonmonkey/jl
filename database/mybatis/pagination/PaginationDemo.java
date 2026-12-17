package database.mybatis.pagination;

import database.mybatis.basic.Student;
import database.mybatis.dynamic.SearchCriteria;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.InputStream;
import java.util.List;

/*
 * 命令行运行（jl 根目录执行）：
 *
 * javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database\mybatis\basic\*.java database\mybatis\dynamic\*.java database\mybatis\pagination\*.java
 *
 * java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar;C:\Users\lenovo\.m2\repository\org\mybatis\mybatis\3.5.13\mybatis-3.5.13.jar" database.mybatis.pagination.PaginationDemo
 */

/**
 * MyBatis 分页查询 —— LIMIT + 动态条件
 *
 * 分页 = 一次只查一页，而不是把全表查出来。
 * 数据量大时必须分页，不然一次查几万条会卡死。
 *
 * 公式：
 * - offset（跳过几条）= (当前页 - 1) * 每页大小
 * - 总页数 = 总数 / 每页大小（向上取整）
 */
public class PaginationDemo {

    public static void main(String[] args) throws Exception {
        String config = "database/mybatis/pagination/mybatis-config.xml";
        InputStream in = Resources.getResourceAsStream(config);
        SqlSessionFactory factory = new SqlSessionFactoryBuilder().build(in);

        try (SqlSession session = factory.openSession()) {
            StudentMapper mapper = session.getMapper(StudentMapper.class);

            // 条件：查分数 >= 60 的（也可以用空条件查全部）
            SearchCriteria criteria = new SearchCriteria();
            criteria.setMinScore(60.0);

            int pageSize = 5;   // 每页 5 条
            int page = 1;       // 当前页

            // ========== 先查总数，算总页数 ==========
            int total = mapper.count(criteria);
            int totalPages = (int) Math.ceil(total / (double) pageSize);
            System.out.println("总数：" + total + "，每页 " + pageSize + " 条，共 " + totalPages + " 页\n");

            // ========== 翻页：逐页打印 ==========
            for (page = 1; page <= totalPages; page++) {
                int offset = (page - 1) * pageSize;   // 关键公式
                List<Student> list = mapper.searchPage(criteria, offset, pageSize);

                System.out.println("--- 第 " + page + " 页（offset=" + offset + "） ---");
                list.forEach(s -> System.out.println("    " + s));
            }
        }

        System.out.println("\n完成");
    }
}
