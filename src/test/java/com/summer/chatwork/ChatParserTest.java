package com.summer.chatwork;

import com.summer.chatwork.model.ChatMessage;
import com.summer.chatwork.service.ChatParserService;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@SpringBootTest
public class ChatParserTest {

    @Autowired
    private ChatParserService chatParserService;

    @Test
    public void testChatParser() throws IOException {
        // 创建一个测试聊天记录文件
        File testFile = createTestChatFile();

        // 解析文件
        List<ChatMessage> messages = chatParserService.parseChatFile(testFile);

        // 打印解析结果
        System.out.println("解析结果:");
        for (ChatMessage message : messages) {
            System.out.println(message);
            System.out.println("---");
        }

        // 清理测试文件
        testFile.delete();
    }

    private File createTestChatFile() throws IOException {
        File file = new File("test_chat.txt");

        try (FileWriter writer = new FileWriter(file)) {
            writer.write("张三(wx19853)  2025-09-15 21:23:11\n");
            writer.write("你好，可以帮我注册个账号吗\n");
            writer.write("另外还需要开通权限\n");
            writer.write("\n");
            writer.write("李四(wx28746)  2025-09-16 09:15:30\n");
            writer.write("早上好，能帮我查一下项目进度吗\n");
            writer.write("我需要向领导汇报\n");
        }

        return file;
    }
}
