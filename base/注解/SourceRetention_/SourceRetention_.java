import java.lang.annotation.*;

/**
 * 学习目标：亲眼验证 SOURCE 级别注解——编译后就蒸发
 *
 * SOURCE 注解：只存在于 .java 源码，javac 用完就扔，不写进 .class
 *
 * 验证三步：
 *   javac -encoding UTF-8 SourceRetention_.java
 *   java SourceRetention_     ← 反射读 → false / null
 *   javap -v Checked          ← 字节码里搜不到 SourceTag，任何注解区都没有
 *
 * 对比 ClassRetention_：CLASS 级别在字节码里有 RuntimeInvisibleAnnotations，
 * SOURCE 级别连这个区都不存在。
 */
public class SourceRetention_ {

    public static void main(String[] args) {
        Class<?> clazz = Checked.class;

        // 其实源码里写 clazz.getAnnotation(SourceTag.class) 都能编译通过
        // （注解类型本身还在），但运行时永远取不到贴的记录
        System.out.println("反射判断有没有 @SourceTag："
                + clazz.isAnnotationPresent(SourceTag.class));   // false
        System.out.println("反射取注解对象："
                + clazz.getAnnotation(SourceTag.class));         // null
    }
}

// ==================== 定义一个 SOURCE 级别注解 ====================

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.SOURCE)   // ← 只活到编译期
@interface SourceTag {
    String note() default "no-note";
}

@SourceTag(note = "这行标记编译完就消失了")
class Checked {
    public void doWork() {
        System.out.println("业务逻辑");
    }
}
