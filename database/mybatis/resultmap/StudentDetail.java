package database.mybatis.resultmap;

/**
 * 学生详情 —— 学生自己的信息 + 一个嵌套的班级对象
 *
 * 一条 JOIN SQL 查出来的结果：
 * 学生的列 → 填到本类的字段
 * 班级的列 → 填到 classInfo 这个嵌套对象里
 */
public class StudentDetail {

    private int id;
    private String name;
    private int age;
    private double score;

    // 嵌套对象：MyBatis 会自动 new 一个 ClassInfo 塞进来
    private ClassInfo classInfo;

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

    public ClassInfo getClassInfo() {
        return classInfo;
    }

    public void setClassInfo(ClassInfo classInfo) {
        this.classInfo = classInfo;
    }

    @Override
    public String toString() {
        return "StudentDetail{id=" + id + ", name='" + name + "', age=" + age
                + ", score=" + score + ", classInfo=" + classInfo + "}";
    }
}
