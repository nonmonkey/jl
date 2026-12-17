import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

/**
 * 学习目标：NIO.2 —— Paths / Path / Files（Java 7+ 推荐的现代文件操作）
 *
 * 对比老式 File：
 * - Path 比 File 不可变、更安全；Files 的删除失败会【抛异常】（File.delete 静默 false）
 * - Files 自带 copy/move/walk 等高级操作，不用手写递归
 * - Spring Boot 配置文件读取、现代项目里几乎都用这套
 *
 * 关系：Path = 文件路径对象；Files = 针对 Path 的静态操作工具类
 */
public class PathsFiles_ {

    public static void main(String[] args) throws IOException {
        Path demo = Paths.get("demo_tmp2");
        // 上一轮如果中途异常，会残留 demo_tmp2 导致 createFile 抛 FileAlreadyExistsException
        // 所以开头先清掉残留 —— 让程序可以反复运行（幂等）
        if (Files.exists(demo)) {
            deleteRecursively(demo);
            System.out.println("[清理] 删除了上一轮的残留目录");
        }

        System.out.println("========== 1. Path 基本操作 ==========");
        Path p = Paths.get("demo_tmp2/子目录/x.txt");
        System.out.println("名字：" + p.getFileName());                 // x.txt
        System.out.println("父路径：" + p.getParent());                  // demo_tmp2/子目录
        System.out.println("级数：" + p.getNameCount());                 // 3
        System.out.println("第 0 段：" + p.getName(0));                  // demo_tmp2
        System.out.println("绝对路径：" + p.toAbsolutePath());
        // resolve = 往后面接；relativize = 算相对
        System.out.println("resolve：" + Paths.get("a/b").resolve("c.txt"));
        System.out.println("relativize：" + Paths.get("/a/b").relativize(Paths.get("/a/b/c/d")));

        System.out.println("\n========== 2. 创建与判断 ==========");
        Files.createDirectories(demo.resolve("子目录"));     // 连父带子
        Path file = demo.resolve("子目录/x.txt");
        Files.createFile(file);
        System.out.println("exists：" + Files.exists(file));
        System.out.println("notExists：" + Files.notExists(Paths.get("无.txt")));
        System.out.println("是普通文件：" + Files.isRegularFile(file));
        System.out.println("是目录：" + Files.isDirectory(demo));
        System.out.println("可读？" + Files.isReadable(file) + " 可执行？" + Files.isExecutable(file));
        System.out.println("大小：" + Files.size(file));

        System.out.println("\n========== 3. copy / move / delete ==========");
        Path copy = demo.resolve("x-copy.txt");
        Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);   // 已存在则覆盖
        System.out.println("复制完成：" + copy);

        Path moved = demo.resolve("改名后的.txt");
        Files.move(copy, moved, StandardCopyOption.REPLACE_EXISTING);  // move 兼做改名
        System.out.println("移动/改名完成：" + moved);

        Files.delete(moved);                    // 失败抛异常（对比 File.delete 返回 false）
        System.out.println("删除完成");
        try {
            Files.delete(demo);                 // 目录非空 → 抛 DirectoryNotEmptyException
        } catch (DirectoryNotEmptyException e) {
            System.out.println("删非空目录被拒绝：" + e.getClass().getSimpleName());
        }

        System.out.println("\n========== 4. 遍历（不用手写递归！） ==========");
        // list：只列一层（返回 Stream<Path>，学过集合/Lambda 正好用上）
        try (Stream<Path> s = Files.list(demo)) {
            System.out.println("一层内容：" + s.map(Path::getFileName).toList());
        }
        // walk：递归整棵树，还带文件属性
        try (Stream<Path> s = Files.walk(demo)) {
            System.out.println("整棵树：");
            s.forEach(path -> System.out.println("  " + demo.relativize(path)
                    + (Files.isDirectory(path) ? " [目录]" : "")));
        }
        // try-with-resources：Stream 也是 AutoCloseable，用 try 包住（后面 try 章节见过）

        System.out.println("\n========== 5. 清理演示目录 ==========");
        deleteRecursively(demo);
        System.out.println("demo_tmp2 已清理：" + Files.notExists(demo));

        // 小练习：
        // 1) 用 Files.walk + filter，统计当前目录所有 .java 文件数量
        // 2) Files.readString 读一个文件，用 contains 判断有没有 "class"
    }

    /** 递归删除目录：从最深层开始删（深的在前），才能删掉非空目录 */
    static void deleteRecursively(Path root) throws IOException {
        try (Stream<Path> s = Files.walk(root)) {
            s.sorted((a, b) -> b.getNameCount() - a.getNameCount())
             .forEach(path -> {
                 try { Files.delete(path); } catch (IOException ignored) {}
             });
        }
    }
}
