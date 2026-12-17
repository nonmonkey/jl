import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.util.*;

/**
 * 学习目标：模拟 Spring MVC 的 @RequestMapping 是怎么实现的
 *
 * 真实 Spring 的流程：
 * 1. 启动时：扫描所有 @Controller 类 → 把 @RequestMapping 的 URL 登记到"路由表"
 * 2. 运行时：浏览器请求 /user → 查路由表 → 反射调用对应方法
 *
 * 下面用一个小 DispatcherServlet 完整模拟这两步
 */
public class RequestMapping_ {

    public static void main(String[] args) throws Exception {

        // ========== 1. 框架启动：扫描注册，构建路由表 ==========
        System.out.println("=== 框架启动，扫描路由 ===");
        DispatcherServlet servlet = new DispatcherServlet();
        servlet.register(new UserController());
        servlet.register(new OrderController());

        // ========== 2. 模拟浏览器发请求 ==========
        System.out.println("\n=== 模拟收到 HTTP 请求 ===");
        servlet.handleRequest("/user");       // 命中
        servlet.handleRequest("/user/add");   // 命中
        servlet.handleRequest("/order/list"); // 命中
        servlet.handleRequest("/abc");        // 404
    }
}

// ==================== 定义注解（只是个标签） ====================

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)   // 必须 RUNTIME，否则运行时反射读不到
@interface RequestMapping {
    String value();  // URL 路径，如 "/user"
}

// ==================== "控制器"：贴标签的业务代码 ====================

class UserController {

    @RequestMapping("/user")
    public void userHome() {
        System.out.println("  → 返回用户首页");
    }

    @RequestMapping("/user/add")
    public void addUser() {
        System.out.println("  → 执行添加用户");
    }
}

class OrderController {

    @RequestMapping("/order/list")
    public void orderList() {
        System.out.println("  → 查询订单列表");
    }
}

// ==================== "框架"：扫描 + 分发 ====================

class DispatcherServlet {

    // 路由表：URL → {控制器对象, 方法}
    private final Map<String, Object[]> handlerMapping = new HashMap<>();

    // 第1步：扫描——遍历所有方法，贴了标签的登记进路由表
    public void register(Object controller) {
        Class<?> clazz = controller.getClass();
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(RequestMapping.class)) {
                // 读出标签里的内容（URL 路径）
                RequestMapping anno = method.getAnnotation(RequestMapping.class);
                String url = anno.value();
                handlerMapping.put(url, new Object[]{controller, method});
                System.out.println("注册路由：" + url + " → "
                        + clazz.getSimpleName() + "." + method.getName() + "()");
            }
        }
    }

    // 第2步：分发——请求来了，查表，反射调用
    public void handleRequest(String url) throws Exception {
        System.out.println("收到请求：" + url);

        Object[] handler = handlerMapping.get(url);
        if (handler == null) {
            System.out.println("  ✗ 404 未找到对应处理");
            return;
        }

        Object controller = handler[0];
        Method method = (Method) handler[1];
        method.invoke(controller);  // 这就是"执行注解内容"的地方
    }
}
