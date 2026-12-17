package com.example.app.l02di;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 【第 2 课】依赖注入（DI）三种方式演示
 *
 * ================ 什么是 Bean？ ==================
 * Bean = 不由你 new，而是交给 Spring 容器创建和管理的对象。
 * 你写"图纸"（类 + 注解），Spring 启动时按图纸反射创建"实物"放进容器
 * （本质是个大 Map：名字 → 实例），之后全程由容器负责。
 *
 * ================ Bean 的作用与功能 ================
 * ① 生命周期管理：创建、初始化、销毁全由容器负责
 *    - 默认单例（singleton）：整个应用只创建一次（上一轮实测：构造器只跑一次）
 *    - 依赖决定创建顺序，具体流程（递归）：
 *        preInstantiateSingletons() 遍历所有图纸
 *          └─ 轮到 getBean("diController")
 *              ├─ 发现构造器需要 AliyunSmsService / SmsService 两个参数
 *              ├─ resolveDependency → 先 getBean("aliyunSmsService")  ← 递归！
 *              │     └─ 完整创建 AliyunSmsService（构造器 → @PostConstruct）
 *              ├─ resolveDependency → 先 getBean("tencent")
 *              │     └─ 完整创建 TencentSmsService
 *              └─ 参数备齐 → Constructor.newInstance(this, 两个Bean) → 构造器才执行
 *        所以下面实测打印顺序是：Aliyun构造 → Tencent构造 → DIController构造 → @PostConstruct
 *    - 钩子方法：@PostConstruct（构造器跑完、字段赋值完后立刻执行，做初始化）
 *               @PreDestroy（容器关闭销毁该 Bean 前执行，做释放：关连接、刷缓存）
 *               注意：@PreDestroy 只在"优雅关闭"时执行；
 *               stop.bat 是强杀进程，钩子没机会跑 → 用 /demo/shutdown 演示
 *
 * ② 单例复用 + 共享：所有要它的地方拿到的是同一个实例
 *    - 省重复 new 的开销；连接池、缓存这类"必须全局唯一"的对象只能这么管
 *    - 注意：单例被多线程共用，成员变量别存请求级状态（线程安全陷阱）
 *
 * ③ 自动装配（这是 DI 的前提）：它自己是 Bean，才能被注入给别的 Bean
 *    - DIController 从没 new 过 AliyunSmsService，换实现只改注解不改代码
 *      （把 @Service 挪到另一个实现类，业务代码一行不动 → 面向接口编程）
 *
 * ④ 增强的前提（AOP 挂点）：@Transactional / @Validated / @Cacheable
 *    都是容器给 Bean 套一层"代理对象"来实现的——不是 Bean 就没有代理，
 *    注解全部失效（这就是为什么 @Transactional 加在普通 new 的对象上没用）
 *
 * ⑤ 第三方类也能变成 Bean：类不是你写的、没法贴 @Component 怎么办？
 *    在 @Configuration 类里写 @Bean 方法，返回值就会被注册进容器
 *    （Spring Boot 自动配置就是这样把 DataSource、ObjectMapper 注册成 Bean 的）
 *
 * ================ 怎么定义 / 查找 ==================
 * 注解派：@Component（通用）@Service @Repository @Controller/@RestController
 *        （后三个是 @Component 的"语义化马甲"，功能相同、含义不同）
 * 方法派：@Configuration 类里的 @Bean 方法
 * 名字：默认 = 类名首字母小写（aliyunSmsService）；自定义：@Service("tencent")
 * 查找：按类型找；同类型多个 → @Qualifier 指名，或 @Primary 设默认
 * 范围：默认 singleton；@Scope("prototype") = 每次注入都新建
 *
 * ================ 注入的三种方式 ==================
 * 方式1（推荐）：构造器注入 —— 见本类构造器（不可变、缺依赖启动就报错）
 * 方式2：字段上 @Autowired（能直接写字段，但不可变、难测试，不推荐）
 * 方式3：@Configuration + @Bean 注册，再照常注入使用（第三方类专用）
 */
@RestController
public class DIController {

    private final SmsService aliyun;
    private final SmsService tencent;

    // 构造器注入：参数类型/名字匹配容器里的 Bean，自动传进来
    // @Qualifier("tencent") → 接口有两个实现时，指定要名字为 tencent 的那个
    public DIController(AliyunSmsService aliyun, @Qualifier("tencent") SmsService tencent) {
        System.out.println(">>> DIController 构造器执行了！发生在启动阶段，且只此一次");
        this.aliyun = aliyun;
        this.tencent = tencent;
    }

    @PostConstruct
    public void init() {
        System.out.println(">>> [@PostConstruct] 构造器跑完、依赖已赋值，现在做初始化");
    }

    @PreDestroy
    public void shutdown() {
        System.out.println(">>> [@PreDestroy] 容器关闭，销毁我（释放资源的时机）");
    }

    @GetMapping("/sms/aliyun")
    public String smsAliyun() {
        return aliyun.send("13800000000");
    }

    @GetMapping("/sms/tencent")
    public String smsTencent() {
        return tencent.send("13900000000");
    }
}
