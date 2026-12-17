import java.io.*;

/**
 * 学习目标：字节流 InputStream / OutputStream（java.io）
 *
 * 核心概念：
 * - "流" = 数据的管道，一端连着数据源，一端连着你的程序
 * - 字节流读的是【原始字节】(byte)，图片/视频/可执行文件/任何文件都能处理
 * - InputStream 只能读进来，OutputStream 只能写出去（方向是相对"程序"而言）
 *
 * 常用实现类（先记这 4 个）：
 *   读：FileInputStream（节点流）、BufferedInputStream（缓冲流）
 *   写：FileOutputStream（节点流）、BufferedOutputStream（缓冲流）
 *
 * 铁律：流用完必须 close()！最省事的写法 = try-with-resources（try(...)）
 */
public class ByteStream_ {

    public static void main(String[] args) throws IOException {
        File dir = new File("demo_tmp3");
        dir.mkdirs();
        File src = new File(dir, "源文件.dat");
        File dst = new File(dir, "拷贝.dat");

        System.out.println("========== 1. 字节流写入（FileOutputStream） ==========");
        // try( ) 里声明流 = try-with-resources：离开 try 自动 close（倒序关）
        try (FileOutputStream out = new FileOutputStream(src)) {
            out.write(65);                       // 写 1 个字节（A）
            out.write(new byte[]{66, 67, 68});   // 写字节数组 BCD
            out.write(10);                       // 换行符
        }
        System.out.println("写入完成：" + src.getName() + "，" + src.length() + " 字节");

        // append=true：追加而不覆盖
        try (FileOutputStream out = new FileOutputStream(src, true)) {
            out.write("追加的中文abc".getBytes("UTF-8"));
        }

        System.out.println("\n========== 2. 字节流读取（FileInputStream） ==========");
        try (FileInputStream in = new FileInputStream(src)) {
            int b;
            System.out.print("逐字节读：");
            while ((b = in.read()) != -1) {      // read() 返回 0~255，读完返回 -1
                System.out.print(b + " ");
            }
            System.out.println();
        }
        // 注意：读过的流不能"倒回去"再读，要再读得重新 open

        System.out.println("\n========== 3. 自己用缓冲区拷贝文件（性能关键） ==========");
        // 逐字节拷贝太慢（每字节一次 IO）；用 byte[] 缓冲，一次搬 8KB
        long start = System.nanoTime();
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {   // 一次最多读 8192 字节，返回实际读到的数
                out.write(buf, 0, n);            // 只写实际读到的部分！
            }
        }
        System.out.println("缓冲拷贝完成，耗时 " + (System.nanoTime() - start) / 1000 + "μs");
        System.out.println("两个文件一样大？" + (src.length() == dst.length()));

        System.out.println("\n========== 4. 缓冲流（现成的缓冲区） ==========");
        // BufferedInputStream/BufferedOutputStream = 帮你把缓冲做好，套在节点流外面（装饰器模式）
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(src));
             BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(new File(dir, "拷贝2.dat")))) {
            int b;
            while ((b = in.read()) != -1) out.write(b);
            // 看着像逐字节，其实内部攒够一大块才真读写 —— 性能反而好
        }
        System.out.println("缓冲流拷贝完成");

        System.out.println("\n========== 5. 为什么必须 close？ ==========");
        // 写流有"缓冲区"：数据可能还在内存里没落盘；close()/flush() 才保证写出去
        // 不关文件句柄会泄漏（文件一直被占用，删不掉——Windows 上特别明显）

        // 清理
        for (File f : dir.listFiles()) f.delete();
        dir.delete();

        // 小练习：
        // 1) 把任意一张图片拷贝一份，比较 MD5/长度确认一模一样
        // 2) 故意不 close 写流就删文件，观察 Windows 的"文件被占用"现象（做完记得还原）
    }
}
