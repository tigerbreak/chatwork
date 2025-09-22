package com.summer.chatwork.service;

import com.summer.chatwork.model.ChatMessage;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
@Service
public class ChatParserService {
    // 正则表达式模式：匹配 "姓名(工号) 时间" 格式
    private static final Pattern MESSAGE_HEADER_PATTERN =
            Pattern.compile("^(.+?)\\((.+?)\\)\\s+(\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2})$");

    /**
     * 解析聊天记录文件
     * @param file 聊天记录文件
     * @return 解析出的聊天消息列表
     */
    public List<ChatMessage> parseChatFile(File file) throws IOException {
        List<ChatMessage> messages = new ArrayList<>();
        String filename = file.getName();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {

            String line;
            ChatMessage currentMessage = null;
            StringBuilder contentBuilder = null;

            while ((line = reader.readLine()) != null) {
                // 尝试匹配消息头
                Matcher matcher = MESSAGE_HEADER_PATTERN.matcher(line);

                if (matcher.find()) {
                    // 如果已经有正在处理的消息，先保存
                    if (currentMessage != null && contentBuilder != null) {
                        currentMessage.setContent(contentBuilder.toString().trim());
                        messages.add(currentMessage);
                    }

                    // 创建新消息
                    String senderName = matcher.group(1).trim();
                    String senderId = matcher.group(2).trim();
                    String timeString = matcher.group(3).trim();

                    // 解析时间
                    LocalDateTime timestamp = parseDateTime(timeString);

                    currentMessage = new ChatMessage();
                    currentMessage.setSenderName(senderName);
                    currentMessage.setSenderId(senderId);
                    currentMessage.setTimestamp(timestamp);
                    currentMessage.setSourceFile(filename);

                    // 重新初始化内容构建器
                    contentBuilder = new StringBuilder();

                } else if (currentMessage != null && contentBuilder != null) {
                    // 处理消息内容（可能是多行）
                    if (!line.trim().isEmpty()) {
                        if (contentBuilder.length() > 0) {
                            contentBuilder.append("\n");
                        }
                        contentBuilder.append(line);
                    }
                }
            }

            // 处理最后一条消息
            if (currentMessage != null && contentBuilder != null) {
                currentMessage.setContent(contentBuilder.toString().trim());
                messages.add(currentMessage);
            }
        }

        System.out.println("从文件 " + filename + " 解析出 " + messages.size() + " 条消息");
        return messages;
    }

    /**
     * 解析时间字符串
     * @param timeString 时间字符串，格式：yyyy-MM-dd HH:mm:ss
     * @return LocalDateTime对象
     */
    private LocalDateTime parseDateTime(String timeString) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(timeString, formatter);
        } catch (Exception e) {
            System.err.println("时间解析错误: " + timeString);
            return LocalDateTime.now();
        }
    }
}
