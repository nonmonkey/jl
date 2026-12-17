import java.lang.annotation.*;
import java.util.*;

/**
 * 学习目标：封装一个"贴在类上"的注解（ElementType.TYPE）
 *
 * 三步：
 * 1. 定义注解：@interface + @Target(TYPE) + @Retention
 * 2. 贴到类上
 * 3. 反射读取：clazz.getAnnotation(...)
 */
public class ClassAnnotation_ {

    public static void main(String[] args) {

        // 第3步：反射读取类上的注解
        List<Class<?>> table = Arrays.asList(UserTable.class, OrderTable.class);

        for (Class<?> clazz : table) {
            // 判断类上有没有这个注解
            if (clazz.isAnnotationPresent(MyTable.class)) {
                // 取出注解对象，读里面的属性
                MyTable anno = clazz.getAnnotation(MyTable.class);
                System.out.println(clazz.getSimpleName()
                        + " → 表名：" + anno.name()
                        + "，主键：" + anno.id()
                        + "，建表：" + (anno.create() ? "是" : "否"));
            }
        }
    }
}

// ==================== 第1步：定义注解 ====================

@Target(ElementType.TYPE)              // 只能贴在 类/接口/枚举 上
@Retention(RetentionPolicy.RUNTIME)    // 运行时反射可读
@interface MyTable {
    String name();                     // 必填属性（无 default）
    String id() default "id";          // 选填属性（有 default）
    boolean create() default true;
}

// ==================== 第2步：贴到类上 ====================

@MyTable(name = "t_user", id = "user_id")
class UserTable {
    private String userName;
    private int age;
}

@MyTable(name = "t_order", create = false)   // id 用默认值 "id"
class OrderTable {
    private double amount;
}
