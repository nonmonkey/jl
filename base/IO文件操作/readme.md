# IO / 文件操作

> 目标：拿到任何"读写文件/处理文件"的需求，能立刻选对 API 并写出来。

## 学习顺序（按编号跑代码）

| 顺序 | 文件 | 内容 | 什么时候用 |
|------|------|------|-----------|
| 1 | `File_.java` | File：增删查、列目录、递归遍历 | 只操作"文件本身"，不碰内容 |
| 2 | `PathsFiles_.java` | NIO：Path + Files（copy/move/walk） | 现代写法，管理文件 |
| 3 | `ByteStream_.java` | 字节流：InputStream/OutputStream、缓冲、try-with-resources | 图片/视频/二进制/大文件 |
| 4 | `CharStream_.java` | 字符流：Reader/Writer、编码乱码原理 | 文本文件手动挡 |
| 5 | `FilesIO_.java` | Files 一行流：readString/writeString/按行 | **日常首选**，文本小文件 |

每个文件跑法（jl 根目录）：

```powershell
javac -encoding UTF-8 "base\IO文件操作\File_.java"
java -cp "base\IO文件操作" File_
```

或 IDEA 里直接点绿色三角（推荐）。所有演示都在 `demo_tmp*` 临时目录里自拉自打，跑完自动删，可重复运行。

## 全景图（背这张表就够了）

```
                 ┌ 输入(读进程序)          输出(写出程序) ┐
按数据单位 ─┬ 字节 ┃ InputStream            OutputStream   ┃ 任何文件(图片/视频/...)
            └ 字符 ┃ Reader                 Writer         ┃ 纯文本
按功能     ─┬ 节点(直接连数据源)  FileInputStream / FileReader ...
            └ 缓冲(套一层提速)    BufferedInputStream / BufferedReader ...
桥接: InputStream --InputStreamReader(带编码)--> Reader      （反向同理）
现代一行流: java.nio.file.Files.writeString/readString/readAllLines/walk/copy
```

## 常见坑

1. **乱码**：写入和读取的编码必须一致；统一 UTF-8（本项目所有文件如此）
2. **忘 close**：写的数据可能还在缓冲区没落盘；一律 try-with-resources
3. **File.delete 静默失败**：返回 false 不报错（删非空目录、文件被占用）；要报错用 `Files.delete`
4. **流不能回读**：读完就到尾了，再读要重新打开
5. **逐字节拷贝慢**：要么 byte[] 缓冲，要么直接用 Buffered 流/Files.copy
6. **大文件别 readAllBytes**：GB 级文件会把内存撑爆，用流/lines() 逐行处理

## 和后面课程的呼应

- try-with-resources 细节见 `异常处理` 模块
- `Files.walk/list/lines` 返回的都是 Stream —— 结合 `集合` + `Lambda表达式` 模块
- Spring Boot 读 application.yml、上传文件下载文件，本质全是这套 IO
