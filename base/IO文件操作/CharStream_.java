import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * 学习目标：字符流 Reader / Writer + 编码问题
 *
 * 字节流 vs 字符流（面试常考）：
 * - 字节流：搬 byte，啥文件都能处理；但按字节切中文会"切半"→ 乱码风险
 * - 字符流：搬 char/文本，内部自动处理编码转换 → 只适合文本文件
 * - 一个汉字：UTF-8 占 3 字节，GBK 占 2 字节 → 字节流按 2 切 UTF-8 中文必乱码
 *
 * 常用实现类：
 *   FileReader/FileWriter（节点）  BufferedReader/BufferedWriter（缓冲，readLine 神器）
 */
public class CharStream_ {

    public static void main(String[] args) throws IOException {
        File dir = new File("demo_tmp4");
        dir.mkdirs();
        File txt = new File(dir, "中文.txt");
        String content = "第一行：你好 Java\n第二行：IO 不难\n第三行：done";

        System.out.println("========== 1. 先制造一次乱码（理解编码） ==========");
        // 用字节流按 UTF-8 写入
        try (FileOutputStream out = new FileOutputStream(txt)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
        // 再用字节流【逐字节】读回来直接打印 → 中文被字节切断
        try (FileInputStream in = new FileInputStream(txt)) {
            byte[] all = new byte[(int) txt.length()];
            in.read(all);
            System.out.println("按 GBK 解 UTF-8 字节：" + new String(all, "GBK"));  // 乱码现场
        }

        System.out.println("\n========== 2. 字符流读写（FileReader/FileWriter） ==========");
        // 转接头：OutputStreamWriter 把【字符】按 UTF-8 编码后交给字节流
        // （为什么不用现成的 FileWriter？它的构造器早年不能指定编码，JDK 11 才支持；
        //   老代码里 FileWriter 用系统默认编码，换环境就乱码——所以手动套转接头最保险）
        try (Writer w = new OutputStreamWriter(new FileOutputStream(txt), StandardCharsets.UTF_8)) {
            w.write(content);
        }
        // 效果在文件里，看不见？当场读回来验证（Files.readString 默认按 UTF-8 解码）
        System.out.println("刚写入的文件读回：\n" + java.nio.file.Files.readString(txt.toPath()));
        try (Reader r = new InputStreamReader(new FileInputStream(txt), StandardCharsets.UTF_8)) {
            char[] buf = new char[16];
            int n;
            System.out.print("字符流读回：");
            while ((n = r.read(buf)) != -1) System.out.print(new String(buf, 0, n));
            System.out.println();
        }
        // InputStreamReader = 字节流→字符流的"转接头"（桥），编码就在它这里翻译

        System.out.println("\n========== 3. BufferedReader：按行读取（最常用） ==========");
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(txt), StandardCharsets.UTF_8))) {
            String line;
            int no = 1;
            while ((line = br.readLine()) != null) {   // readLine 去掉行尾换行符
                System.out.println("  第" + no++ + "行：" + line);
            }
        }

        System.out.println("\n========== 4. BufferedWriter：按行写 + 换行 ==========");
        File out2 = new File(dir, "输出.txt");
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(out2), StandardCharsets.UTF_8))) {
            bw.write("编号\t内容");
            bw.newLine();                              // 换行（跨平台，别硬写 \r\n）
            bw.write("1\t生成的行");
            bw.newLine();
        }
        System.out.println("写出完成：" + out2.getName());

        System.out.println("\n========== 5. 记住这条线 ==========");
        // 字节流 --InputStreamReader/OutputStreamWriter(转接头+编码)--> 字符流
        //                        └ BufferedReader/Writer 再套一层（缓冲+按行）
        // 这套"套娃"就是装饰器模式：Java IO 类图的骨架

        for (File f : dir.listFiles()) f.delete();
        dir.delete();

        // 小练习：
        // 1) 用 BufferedReader+BufferedWriter 把某 .java 文件每行前加行号写出
        // 2) 把文件用 GBK 写、用 UTF-8 读，观察乱码，再修正
    }
}
