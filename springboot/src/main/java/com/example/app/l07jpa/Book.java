package com.example.app.l07jpa;

import jakarta.persistence.*;

/**
 * 【第 7 课】JPA 实体类：一个类 = 数据库一张表（ORM 对象关系映射）
 *
 * @Entity            → 告诉 JPA：这个类对应一张表
 * @Table(name=...)   → 表名（只写表名！连接地址在 application.yml 的 datasource.url 里，
 *                      别把 jdbc URL 写到这里——name 不是"数据库在哪"，是"表叫什么"）
 * @Id @GeneratedValue → 主键自增
 * @Column(nullable=false) → 列非空（第 8 课事务回滚会用到这个约束）
 *
 * 启动时 JPA 反射读这些注解 → 按 ddl-auto 规则建表/改表
 */
@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)      // 数据库层非空约束
    private String title;

    private Double price;

    public Book() {}               // JPA 要求必须有构造器

    public Book(String title, Double price) {
        this.title = title;
        this.price = price;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
