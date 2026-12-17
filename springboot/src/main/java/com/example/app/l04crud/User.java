package com.example.app.l04crud;

import lombok.Data;

/**
 * 【第 4 课】Lombok：@Data 一个注解 = getter + setter + toString + equals
 *
 * 编译期生效：Lombok 在编译时直接修改字节码，把方法"塞"进类里
 * （这就是 RetentionPolicy.SOURCE 的典型例子——运行前就完成使命！）
 */
@Data
public class User {
    private Long id;
    private String name;
    private Integer age;

    public User() {}

    public User(Long id, String name, Integer age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }
}
