# 运行示例 —— 两种方法

## 方法 1：IDEA 点运行（推荐）

打开 `.java` 文件，`main` 方法左边的**绿色三角**，点一下就跑。

## 方法 2：命令行（jl 根目录执行）

**跑 Test（无依赖）**

```powershell
javac -encoding UTF-8 test\Test.java
java test.Test
```

**跑 JDBC 示例（连数据库）**

```powershell
# 编译（一次全编）
javac -encoding UTF-8 -cp "C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" database\jdbc\crud\*.java database\jdbc\batch\*.java

# 运行（把类名换成要跑的那个）
java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" database.jdbc.crud.InsertDemo
```
