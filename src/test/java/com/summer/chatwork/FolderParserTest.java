package com.summer.chatwork;

import com.summer.chatwork.model.ChatMessage;
import com.summer.chatwork.service.ChatFileScanner;
import com.summer.chatwork.service.ChatParserService;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@SpringBootTest
public class FolderParserTest {

    @Autowired
    private ChatFileScanner chatFileScanner;

    @Autowired
    private ChatParserService chatParserService;

    @Test
    public void testFolderParsing() throws IOException {
        // 1. 创建一个临时文件夹
        Path tempDir = Files.createTempDirectory("chat_test");
        System.out.println("创建临时文件夹: " + tempDir.toString());

        // 2. 在文件夹中创建几个测试聊天记录文件
        createTestChatFile(tempDir.toFile(), "张三.txt");
        createTestChatFile(tempDir.toFile(), "李四.txt");
        createTestChatFile(tempDir.toFile(), "王五.txt");

        // 3. 扫描文件夹中的文件
        List<File> chatFiles = chatFileScanner.scanChatFiles(tempDir.toString());
        System.out.println("找到 " + chatFiles.size() + " 个聊天文件");

        // 4. 解析每个文件
        for (File file : chatFiles) {
            System.out.println("\n解析文件: " + file.getName());
            List<ChatMessage> messages = chatParserService.parseChatFile(file);

            // 打印解析结果
            for (ChatMessage message : messages) {
                System.out.println("发送人: " + message.getSenderName() +
                        "(" + message.getSenderId() + ")");
                System.out.println("时间: " + message.getTimestamp());
                System.out.println("内容: " + message.getContent());
                System.out.println("---");
            }
        }

        // 5. 清理临时文件（可选）
        deleteDirectory(tempDir.toFile());
        System.out.println("测试完成，临时文件已清理");
    }

    /**
     * 创建测试聊天记录文件
     */
    private void createTestChatFile(File directory, String filename) throws IOException {
        File file = new File(directory, filename);

        try (FileWriter writer = new FileWriter(file)) {
            if (filename.equals("张三.txt")) {
                writer.write("张三(wx19853)  2025-09-15 21:23:11\n");
                writer.write("你好，可以帮我注册个账号吗\n");
                writer.write("另外还需要开通权限\n");
                writer.write("\n");
                writer.write("张三(wx19853)  2025-09-16 08:45:22\n");
                writer.write("昨天的账号注册好了吗\n");
            } else if (filename.equals("李四.txt")) {
                writer.write("李四(wx28746)  2025-09-16 09:15:30\n");
                writer.write("早上好，能帮我查一下项目进度吗\n");
                writer.write("我需要向领导汇报\n");
                writer.write("\n");
                writer.write("李四(wx28746)  2025-09-16 14:30:45\n");
                writer.write("另外还需要一份报告\n");
            } else if (filename.equals("王五.txt")) {
                writer.write("王五(wx39572)  2025-09-16 10:20:15\n");
                writer.write("麻烦你帮我准备一下会议资料\n");
                writer.write("最好是PPT格式\n");
                writer.write("谢谢\n");
            }
        }

        System.out.println("创建测试文件: " + file.getAbsolutePath());
    }

    /**
     * 递归删除目录及其内容
     */
    private void deleteDirectory(File directory) {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        directory.delete();
    }
}
