import java.lang.annotation.*;

/**
 * 学习目标：亲眼验证 CLASS 级别注解的特性
 *
 * CLASS 注解：写进了 .class 字节码，但 JVM 加载后丢弃
 * 所以：反射读不到  ——  但 javap 反编译能看到（RuntimeInvisibleAnnotations）
 *
 * 验证：
 *   javac -encoding UTF-8 ClassRetention_.java
 *   java ClassRetention_          ← 反射读 → null
 *   javap -v Logged               ← 字节码里有 → RuntimeInvisibleAnnotations
 */
public class ClassRetention_ {

    public static void main(String[] args) {
        Class<?> clazz = Logged.class;

        // CLASS 级别注解：JVM 加载时就丢了，反射读不到
        System.out.println("反射判断有没有 @BuildInfo："
                + clazz.isAnnotationPresent(BuildInfo.class));   // false
        System.out.println("反射取注解对象："
                + clazz.getAnnotation(BuildInfo.class));         // null
    }
}

// ==================== 定义一个 CLASS 级别注解 ====================

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.CLASS)    // ← 关键：只保留到字节码
@interface BuildInfo {
    String author() default "unknown";
    String version() default "1.0";
}

// 贴上一个"构建信息"标签：这种信息是给离线工具（打包/审计）看的，
// 程序运行时用不到 → 正是 CLASS 级别的典型适用场景
@BuildInfo(author = "jl", version = "2.3")
class Logged {
    public void doSomething() {
        System.out.println("业务逻辑");
    }
}
