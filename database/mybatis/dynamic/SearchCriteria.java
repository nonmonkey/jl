package database.mybatis.dynamic;

/**
 * 查询条件对象 —— 动态 SQL 的入参
 *
 * 用法：哪个字段有值（非 null），SQL 里就加哪个 WHERE 条件。
 * 全部不传 = 查全部。
 */
public class SearchCriteria {

    private String name;   // 按名字模糊查
    private Integer age;   // 按年龄精确查
    private Double minScore; // 分数下限（score >= minScore）

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Double getMinScore() {
        return minScore;
    }

    public void setMinScore(Double minScore) {
        this.minScore = minScore;
    }
}
