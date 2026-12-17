# Spring Boot 教学项目（配套 jl 学习笔记）

> 前置知识：你已经学过 **注解 + 反射**（`base\注解\`、`base\类\`），
> Spring 的所有魔法 = 扫描注解 + 反射执行，本项目的每个类注释都呼应了这一点。

## 环境（已装好）

- Java 17（Temurin，已有）
- Maven 3.9.16：`C:\Users\lenovo\Desktop\code\tools\apache-maven-3.9.16\bin\mvn.cmd`
- 依赖走阿里云镜像（`C:\Users\lenovo\.m2\settings.xml`）

## 怎么运行（一键脚本，已实测，仿照 yjcg-dashboard 的 ops 模式）

| 操作 | 方法 | 说明 |
|------|------|------|
| **启动** | 双击 `start.bat` | **不重新打包**，直接跑现有 jar（jar 不存在才会打包）→ 打印 `[START] READY` 后打开 http://localhost:9030/hello |
| **启动+重打包** | 命令行 `start.bat build`，或先双击 `build.bat` 再双击 `start.bat` | **改了代码后用这个** |
| **停止** | 双击 `stop.bat` | 按 9030 端口找到进程并杀掉 |

日志：应用日志 `logs\app.log`，JVM 输出 `logs\app.stdout.log`

## 学习顺序（每课一个包，按编号看代码注释）

| 课 | 包 | 内容 | 试一把 |
|----|----|------|--------|
| 0 | `DemoApplication` | 启动类、@SpringBootApplication 三合一 | - |
| 1 | `l01hello` | 第一个 REST 接口、对象自动转 JSON | `curl http://localhost:9030/hello` |
| 2 | `l02di` | IoC 容器、依赖注入、@Qualifier | `curl http://localhost:9030/sms/aliyun` |
| 3 | `l03config` | application.yml、@Value、@ConfigurationProperties、多环境 | `curl http://localhost:9030/config` |
| 4 | `l04crud` | GET/POST/PUT/DELETE、@PathVariable、@RequestBody、Lombok | 见下方 CRUD 命令 |
| 5 | `l05validation` | @Valid 参数校验 | 见下方错误请求 |
| 6 | `l06exception` | 统一返回 Result、全局异常处理 | 看错误返回的 JSON |
| 7 | `l07jpa` | JPA + H2 数据库、方法名生成 SQL、Optional 实战 | `curl http://localhost:9030/books` |
| 8 | `l08transaction` | @Transactional 回滚 vs 无事务 | 对比 `/tx/with` 与 `/tx/without` |
| 9 | `l09aop` | AOP 切面（@Transactional 的原理） | 调 /users 接口看控制台耗时日志 |
| 10 | `l10web` | Filter、拦截器、跨域 CORS | 调 /admin 开头的路径看 401 |
| 11 | `src/test` | MockMvc 测试 | `mvn test` |

## 常用测试命令（PowerShell 里用 curl.exe）

```powershell
# CRUD（第4课）
curl.exe http://localhost:9030/users
curl.exe -X POST http://localhost:9030/users -H "Content-Type: application/json" -d '{\"name\":\"张三\",\"age\":18}'
curl.exe -X PUT http://localhost:9030/users/1 -H "Content-Type: application/json" -d '{\"name\":\"李四\",\"age\":20}'
curl.exe -X DELETE http://localhost:9030/users/1

# 校验失败 → 全局异常处理（第5+6课）
curl.exe -X POST http://localhost:9030/valid/users -H "Content-Type: application/json" -d '{\"name\":\"a\",\"age\":-5}'

# 数据库（第7课）：H2 控制台 http://localhost:9030/h2-console (JDBC URL: jdbc:h2:mem:testdb, 用户 sa, 密码空)
curl.exe -X POST http://localhost:9030/books -H "Content-Type: application/json" -d '{\"title\":\"Java 入门\",\"price\":59.9}'
curl.exe "http://localhost:9030/books/search?keyword=Java"

# 事务对比（第8课）：先跑 without 看脏数据留下，再跑 with 看回滚
curl.exe http://localhost:9030/tx/without
curl.exe http://localhost:9030/books

# 拦截器（第10课）：/admin 开头的会被拦成 401
curl.exe -i http://localhost:9030/admin/any

# 测试（第11课）
& "C:\Users\lenovo\Desktop\code\tools\apache-maven-3.9.16\bin\mvn.cmd" test
```

## 核心思想一句话

**Spring = 启动时反射扫描所有类的注解 → 把对象建好放进容器 → 用注解声明路由/校验/事务/切面 → 运行时按注解分发执行。**
和你手写的 `RequestMapping_.java`（DispatcherServlet + 路由表）是同一个原理，Spring 只是把它做成了工业级。
