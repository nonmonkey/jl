package database.mybatis.basic;

import java.io.Serializable;

/**
 * 实体类（POJO）—— 和数据库表的一行对应
 *
 * MyBatis 查到一行数据后，会自动 new 一个 Student，
 * 把每列的值通过 setter 塞进去（反射）。
 *
 * 所以必须满足：
 * - 有无参构造方法
 * - 有 getter/setter
 * - 字段名（或属性名）和数据库列名能对应上
 *
 * 实现 Serializable：MyBatis 二级缓存要把缓存对象序列化，不实现会报
 * NotSerializableException
 */
public class Student implements Serializable {

    private int id;
    private String name;
    private int age;
    private double score;

    public Student() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', age=" + age + ", score=" + score + "}";
    }
}
