import java.io.IOException;
import java.nio.file.*;
import java.util.List;

/**
 * 学习目标：Files 的"一行搞定"读写（现代 Java 首选，日常 90% 场景用它）
 *
 * 前面的流是"手动挡"，Files 是"自动挡"：
 * - 文本读写：Files.writeString / readString（整个文件一口吞）
 * - 按行读写：Files.readAllLines / write(List)
 * - 二进制：Files.readAllBytes / 大文件才回头用流
 *
 * 原则：文件小于内存 → 用 Files 一行流；文件巨大（GB 级日志）→ 才用流逐块处理
 */
public class FilesIO_ {

    public static void main(String[] args) throws IOException {
        Path demo = Paths.get("demo_tmp5");
        Files.createDirectories(demo);
        Path txt = demo.resolve("note.txt");

        System.out.println("========== 1. 一行写 / 一行读 ==========");
        Files.writeString(txt, "第一行内容\n第二行内容");           // 默认 CREATE+TRUNCATE
        System.out.println("读回：\n" + Files.readString(txt));

        // StandardOpenOption.APPEND：追加（不覆盖旧内容）
        Files.writeString(txt, "\n追加的一行", StandardOpenOption.APPEND);
        System.out.println("追加后：\n" + Files.readString(txt));

        System.out.println("\n========== 2. 按行处理（List<String>） ==========");
        List<String> lines = Files.readAllLines(txt);
        System.out.println("共 " + lines.size() + " 行");
        for (String line : lines) System.out.println("  | " + line);

        // 改一遍再写回：比如每行加前缀
        List<String> newLines = lines.stream().map(l -> "> " + l).toList();
        Files.write(txt, newLines);
        System.out.println("改写后第一行：" + Files.readAllLines(txt).get(0));

        System.out.println("\n========== 3. 大文件流式处理（不全部吞进内存） ==========");
        // lines() 返回 Stream<String>，一行一行流过来，GB 级日志也不怕
        try (var stream = Files.lines(txt)) {
            long count = stream.filter(l -> l.contains(">")).count();
            System.out.println("含 > 的行数：" + count);
        }
        // 逐行实时处理写法：
        try (var br = Files.newBufferedReader(txt)) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println("----line::" + line);
                // 在这里处理每一行（统计/过滤/转存...）
            }
        }

        System.out.println("\n========== 4. 二进制一口吞 ==========");
        Path bin = demo.resolve("bin.dat");
        Files.write(bin, new byte[]{1, 2, 3, (byte) 255});   // 直接收 byte[]
        byte[] back = Files.readAllBytes(bin);
        System.out.println("读回字节：" + java.util.Arrays.toString(back));

        System.out.println("\n========== 5. 选型总结 ==========");
        // 文本小文件读写     → Files.readString / writeString        ← 最常用
        // 文本按行           → Files.readAllLines / Files.write(list) / lines()
        // 二进制小文件       → Files.readAllBytes / Files.write(byte[])
        // 超大文件/网络/图片 → 上一课的流（Buffered 系列）
        // 复制/改名/遍历     → PathsFiles_.java 里的 Files.copy/move/walk

        for (Path p : Files.newDirectoryStream(demo)) Files.delete(p);
        Files.delete(demo);
        System.out.println("演示目录已清理");

        // 小练习：读本项目任意一个 .java，统计包含 "TODO" 或不包含任何注释的行数
    }
}
