package database.mybatis.collection;

import database.mybatis.basic.Student;

import java.util.List;

/**
 * 班级 + 该班所有学生 —— 一对多
 *
 * 一个班级对象里，嵌套一个 Student 的 List。
 * 查出来是"每个班级一行，但每行带着一群学生"。
 */
public class ClassWithStudents {

    private int id;
    private String className;

    // 一对多：一个班级对应多个学生，所以是 List
    private List<Student> students;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public List<Student> getStudents() {
        return students;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
    }

    @Override
    public String toString() {
        return "ClassWithStudents{id=" + id + ", className='" + className
                + "', students=" + students + "}";
    }
}
