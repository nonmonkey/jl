import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/**
 * 学习目标：java.io.File —— 操作"文件和文件夹"本身的类
 *
 * 重点认知：File 只操作"文件信息"（名字/大小/存在与否/增删/列出目录），
 *          它不能读写的"内容"（读写内容要用流：ByteStream_.java）
 *
 * 三个构造方式：
 * - new File("路径")            最常用
 * - new File("父路径", "名字")
 * - Paths.get("路径").toFile()  NIO 转回来
 *
 * 路径分隔符：Windows 是 \，Java 字符串里要写 \\；
 *            但用单斜杠 / 在 Windows 上也能识别（推荐，省事）
 */
public class File_ {

    public static void main(String[] args) throws IOException {
        // 所有演示都在本目录下的 demo_tmp 文件夹里进行，跑完自动删掉
        File demo = new File("demo_tmp");

        System.out.println("========== 1. 创建文件和文件夹 ==========");
        // mkdirs：连父带子一起建（mkdir 只能建一层）
        File sub = new File(demo, "子目录");
        sub.mkdirs();
        System.out.println("创建目录：" + sub.getPath() + " → " + sub.exists());

        File f1 = new File(sub, "a.txt");
        f1.createNewFile();   // 创建空文件（已存在则返回 false，不报错）
        File f2 = new File(sub, "b.txt");
        f2.createNewFile();
        System.out.println("创建文件：" + f1.getName() + "，" + f2.getName());

        System.out.println("\n========== 2. 查询信息 ==========");
        System.out.println("存在吗 isFile：" + f1.isFile());               // 是文件
        System.out.println("存在吗 isDirectory：" + sub.isDirectory());    // 是目录
        System.out.println("存在吗 exists：" + new File("不存在.txt").exists());
        System.out.println("大小（字节）：" + f1.length());                 // 空文件 = 0
        System.out.println("名字：" + f1.getName());                       // a.txt
        System.out.println("父目录：" + f1.getParentFile().getName());      // 子目录
        System.out.println("绝对路径：" + f1.getAbsolutePath());

        System.out.println("\n========== 3. 列出目录内容 ==========");
        // list()：返回名字数组（String）
        System.out.println("list()：" + Arrays.toString(sub.list()));
        // listFiles()：返回 File 对象数组（更常用，能继续调方法）
        File[] files = sub.listFiles();
        for (File f : files) {
            System.out.println("  " + f.getName() + (f.isDirectory() ? " [目录]" : " [文件 " + f.length() + "B]"));
        }

        // 只要 .java 文件？数组也能 filter（手动过滤）
        File srcDir = new File(".");          // 当前目录（跑的时候在 IO文件操作 下）
        File[] javaFiles = srcDir.listFiles(f -> f.getName().endsWith(".java"));
        System.out.println("本目录的 .java 文件：");
        for (File f : javaFiles) System.out.println("  " + f.getName());

        System.out.println("\n========== 4. 递归遍历目录树 ==========");
        printTree(demo, 0);

        System.out.println("\n========== 5. 删除 ==========");
        // delete()：删文件、删"空"目录；删完 demo_tmp 里的东西再逐层删目录
        f1.delete();
        f2.delete();
        System.out.println("删空目录：" + sub.delete() + "，" + demo.delete());
        // 注意：File.delete 失败不抛异常，只返回 false —— 想知道原因得用 Files.delete

        System.out.println("\n========== 6. 路径小知识 ==========");
        System.out.println("相对路径 ./a.txt：" + new File("./a.txt").getAbsolutePath());
        System.out.println("绝对路径 d:/x：" + new File("d:/x").getAbsolutePath());
        System.out.println("路径分隔符：" + File.separator);   // Windows 是 \

        // 小练习：
        // 1) 递归统计一个目录下所有 .java 文件的总大小
        // 2) 用 listFiles + 递归，找出目录里"最大的文件"
    }

    /** 递归打印目录树：缩进表示层级 */
    static void printTree(File dir, int depth) {
        String indent = "  ".repeat(depth);
        System.out.println(indent + "├─ " + dir.getName());
        File[] children = dir.listFiles();
        if (children == null) return;             // 没权限或不是目录
        for (File c : children) {
            if (c.isDirectory()) {
                printTree(c, depth + 1);          // 递归：目录继续往下钻
            } else {
                System.out.println("  ".repeat(depth + 1) + "├─ " + c.getName() + " (" + c.length() + "B)");
            }
        }
    }
}
