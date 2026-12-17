package database.mybatis.resultmap;

/**
 * 班级实体 —— 对应 classes 表的一行
 */
public class ClassInfo {

    private int id;
    private String className;

    public ClassInfo() {
    }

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

    @Override
    public String toString() {
        return "ClassInfo{id=" + id + ", className='" + className + "'}";
    }
}
