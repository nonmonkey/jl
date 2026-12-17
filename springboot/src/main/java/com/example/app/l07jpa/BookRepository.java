package com.example.app.l07jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 【第 7 课】Spring Data JPA 的 Repository
 *
 * ============ JPA 是什么？ ============
 * JPA = Java Persistence API，Java 官方的 ORM（对象关系映射）标准：
 * 操作 Java 对象 = 操作数据库表，SQL 由框架生成。
 *
 * 和你手写过的东西对比（jl\database\）：
 *   JDBC    → 手写 SQL + 手动 rs.getString() 往对象搬数据
 *   MyBatis → 还是手写 SQL，SQL 和对象之间半自动映射
 *   JPA     → SQL 消失：save(book) 自动 INSERT，findById 自动 SELECT
 *
 * 三层关系：
 *   JPA              接口标准（jakarta.persistence.*：@Entity/@Id/EntityManager）
 *   Hibernate        JPA 的实现引擎（真正拼 SQL、跟踪对象脏状态），starter 里自带
 *   Spring Data JPA  再包一层：Repository 接口、方法名生成查询、分页、事务集成
 *
 * ============ 为什么接口没有实现类也能用？ ============
 * 启动时 Spring 为这个接口生成动态代理（和 AOP 同款技术）：
 *   - JpaRepository<Book, Long> 两个泛型 = 实体类型 + 主键类型
 *   - 自带现成方法：save / findById / findAll / deleteById / count / existsById...
 *   - 自定义方法按"方法名规则"解析成 SQL（启动时就解析好，方法名写错直接启动报错）
 *
 * ============ 方法名生成 SQL 的规则（拆词玩） ============
 *   findByTitleLike          → WHERE title LIKE ?
 *   findByPriceGreaterThan   → WHERE price > ?
 *   findByTitleAndPriceLessThanEqual      → WHERE title = ? AND price <= ?
 *   findByTitleLikeOrderByPriceDesc       → ... ORDER BY price DESC
 *   countByPriceGreaterThan  → SELECT count(*) WHERE price > ?
 *   更多关键字：In / Between / IsNull / OrderBy / First10（limit）
 *
 * 代价：复杂多表 join、精细调优的 SQL 不如 MyBatis 直接写来得可控；
 *       单表 CRUD + 领域建模的项目，JPA 效率碾压手写 SQL。
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleLike(String pattern);

    List<Book> findByPriceGreaterThan(Double price);
}
