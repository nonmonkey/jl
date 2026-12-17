package com.example.app.l09aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 【第 9 课】AOP 面向切面：不改动业务代码，给它"横着插一刀"
 *
 * 场景：所有接口打日志 + 统计耗时。不可能每个方法手写计时——
 * AOP 用一个切面统一处理。@Transactional 底层也是这套机制。
 *
 * @Aspect     → 声明这是切面类
 * @Pointcut   → 表达式圈定"对哪些方法生效"（execution 模式：包.类.方法）
 * @Around     → 环绕增强：方法前后都能插代码
 *
 * 原理：Spring 启动时给目标类生成"代理对象"，外部调的其实是代理，
 *       代理先执行切面逻辑，再调真方法。
 */
@Component
@Aspect
public class LogAspect {

    public LogAspect() {
        System.out.println(">>> [LogAspect] 切面类已创建");
    }

    // 圈定：l04crud 包下所有类的所有方法
    // 表达式格式：execution(返回值 com.包路径..(子包) . 类名 .*方法名 (参数))
    //   *            → 任意返回值
    //   l04crud..*   → l04crud 包及子包下的所有类（.. 表示含子包，写 .* 只限本包）
    //   .*(..)       → 任意方法名、任意参数
    @Pointcut("execution(* com.example.app.l04crud..*.*(..))")
    public void myTarget() {}

    // @Around 里引用上面的切面方法名（可复用：多个增强切同一批方法时只写一处表达式）
    // 踩坑记录：切面方法起名 target() 会失效！target/within/args/this/execution/bean
    // 都是 AspectJ 设计器关键字，解析时优先当语法处理，找不到你的方法也【不报错】——
    // 切面类常见坑：一切不匹配都是静默失败，排查先看表达式和方法名
    @Around("myTarget()")
    public Object log(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        Object result = pjp.proceed();          // ← 执行真正的业务方法
        long cost = (System.nanoTime() - start) / 1000;
        System.out.println("[AOP] myTarget - " + pjp.getSignature().toShortString()
                + " 耗时 " + cost + "μs，返回：" + result);
        return result;
    }
}
