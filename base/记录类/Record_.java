import java.util.List;

/**
 * Record —— 记录类（Java 16+，Java 17 正式）
 *
 * 一句话：record = 只用来"装数据"的类，编译器自动帮你生成一堆样板代码。
 *
 * 传统写法（一个普通数据类要写这么多）：
 * <pre>
 *     class Point {
 *         private final int x;
 *         private final int y;
 *         Point(int x, int y) { this.x = x; this.y = y; }
 *         public int x() { return x; }
 *         public int y() { return y; }
 *         // 还要手写 equals / hashCode / toString
 *     }
 * </pre>
 *
 * record 写法（一行搞定，上面那些全自动生成）：
 * <pre>
 *     record Point(int x, int y) {}
 * </pre>
 *
 * record 自动帮你生成：
 * - 所有字段的 final 属性
 * - 全参构造方法
 * - 每个字段的访问方法（方法名 = 字段名，没有 get 前缀）
 * - equals() / hashCode() / toString()
 *
 * record 的限制：
 * - 字段全是 final（创建后不能改）
 * - 不能继承类，不能被子类继承（不能 extends class）
 * - 不能声明额外字段（只有构造参数能当字段）
 * - 可以 implements 接口
 *
 * 什么时候用 record：
 * - 装"不可变数据"的对象（DTO、VO、查询结果、配置项）
 * - 不装"有行为"的对象（业务对象、有状态变更的，用普通 class）
 */
public class Record_ {
    public static void main(String[] args) {
        // ===== 1. 基本使用 =====
        System.out.println("===== 1. 基本使用 =====");
        Point p = new Point(3, 5);
        // 访问方法：字段名直接当方法名，没有 get 前缀（不是 getX 而是 x()）
        System.out.println("x = " + p.x());
        System.out.println("y = " + p.y());
        // toString 自动生成，格式：类名(字段名=值, ...)
        System.out.println("toString: " + p);

        // ===== 2. equals / hashCode 自动按"所有字段"比较 =====
        System.out.println("\n===== 2. equals / hashCode =====");
        Point a = new Point(3, 5);
        Point b = new Point(3, 5);
        System.out.println("a.equals(b) = " + a.equals(b));   // true（字段都一样）
        System.out.println("a == b      = " + (a == b));      // false（不同对象）
        System.out.println("a.hashCode() == b.hashCode() = " + (a.hashCode() == b.hashCode())); // true
        Point c = new Point(3, 6);
        System.out.println("a.equals(c) = " + a.equals(c));   // false（y 不同）

        // ===== 3. 可以加自定义方法 =====
        System.out.println("\n===== 3. 自定义方法 =====");
        System.out.println("到原点距离：" + p.distance());

        // ===== 4. 加校验（compact 构造器） =====
        System.out.println("\n===== 4. 构造时校验 =====");
        try {
            new Score(150);   // 超过 100，触发校验
        } catch (IllegalArgumentException e) {
            System.out.println("校验拦截：" + e.getMessage());
        }
        System.out.println("合法分数：" + new Score(88));

        // ===== 5. 加默认值（紧凑构造器里改） =====
        System.out.println("\n===== 5. 默认值 =====");
        Config cfg = new Config(null, 0);
        System.out.println("host = " + cfg.host());          // 传 null，被改成 localhost
        System.out.println("port = " + cfg.port());          // 传 0，被改成 8080

        // ===== 6. 用集合装 record =====
        System.out.println("\n===== 6. 装进集合 =====");
        List<Point> points = List.of(new Point(1, 1), new Point(3, 5), new Point(3, 5));
        System.out.println("数量：" + points.size());
        System.out.println("包含 (3,5)？" + points.contains(new Point(3, 5)));  // true（equals 生效）

        // ===== 7. record 实现接口 =====
        System.out.println("\n===== 7. 实现接口 =====");
        Animal dog = new Animal("狗", 5);
        System.out.println(dog.name());
        System.out.println(dog.speak());   // 接口方法由 record 自己实现
    }
}

/** 1. 最简单的 record：坐标点 */
record Point(int x, int y) {
    // 可以在 record 里加自定义方法（字段访问还是自动生成的 x() y()）
    double distance() {
        return Math.sqrt(x * x + y * y);
    }
}

/** 2. 带校验的 record：分数（用 compact 构造器做检查） */
record Score(int value) {
    // 紧凑构造器：不写参数列表，直接校验/修改 this.value
    Score {
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("分数必须在 0~100，当前：" + value);
        }
    }
}

/** 3. 带默认值的 record：配置项 */
record Config(String host, int port) {
    Config {
        // 这里可以改字段值（record 字段虽是 final，但构造时改可以）
        if (host == null) {
            host = "localhost";
        }
        if (port == 0) {
            port = 8080;
        }
    }
}

/** 4. record 实现接口 */
interface Soundable {
    String speak();
}

record Animal(String name, int age) implements Soundable {
    @Override
    public String speak() {
        return name + "在叫";
    }
}
