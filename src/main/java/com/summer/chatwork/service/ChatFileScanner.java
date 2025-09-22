package com.summer.chatwork.service;

import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChatFileScanner {

    /**
     * 扫描指定文件夹中的聊天记录文件
     * @param folderPath 文件夹路径
     * @return 聊天文件列表
     */
    public List<File> scanChatFiles(String folderPath) {
        List<File> chatFiles = new ArrayList<>();
        File folder = new File(folderPath);

        // 检查文件夹是否存在
        if (!folder.exists() || !folder.isDirectory()) {
            throw new IllegalArgumentException("文件夹路径不存在或不是目录: " + folderPath);
        }

        // 获取所有文本文件
        File[] files = folder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".txt") ||
                        name.toLowerCase().endsWith(".log"));

        if (files != null) {
            for (File file : files) {
                chatFiles.add(file);
                System.out.println("找到文件: " + file.getName());
            }
        }

        return chatFiles;
    }
}
