package com.summer.chatwork.controller;

import com.summer.chatwork.model.ChatMessage;
import com.summer.chatwork.model.WorkRecord;
import com.summer.chatwork.service.ChatFileScanner;
import com.summer.chatwork.service.ChatParserService;
import com.summer.chatwork.service.WorkRecordService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
@Controller
@RequestMapping("/api/chat-records")

public class ChatRecordController {

    // 注入聊天记录解析服务
    @Autowired
    private ChatParserService chatParserService;

    // 注入工作记录提取服务
    @Autowired
    private WorkRecordService workRecordService;

    // 注入文件扫描服务
    @Autowired
    private ChatFileScanner chatFileScanner;

    /**
     * 健康检查端点
     * 用于验证服务是否正常运行
     *
     * @return 简单的欢迎消息
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("聊天记录工作记录导出服务正常运行中");
    }

    /**
     * 上传并解析单个聊天记录文件
     * 接收用户上传的聊天记录文件，解析并返回工作记录
     *
     * @param file 用户上传的聊天记录文件
     * @return 解析出的工作记录列表（JSON格式）
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadChatFile(@RequestParam("file") MultipartFile file) {
        try {
            // 1. 创建临时文件保存上传的内容
            Path tempFile = Files.createTempFile("chat-", ".txt");
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);

            // 2. 解析聊天记录文件
            List<ChatMessage> messages = chatParserService.parseChatFile(tempFile.toFile());

            // 3. 提取工作记录
            List<WorkRecord> workRecords = workRecordService.extractWorkRecords(messages);

            // 4. 删除临时文件
            Files.deleteIfExists(tempFile);

            // 5. 返回工作记录和统计信息
            return ResponseEntity.ok()
                    .header("X-File-Name", file.getOriginalFilename())
                    .header("X-Message-Count", String.valueOf(messages.size()))
                    .header("X-WorkRecord-Count", String.valueOf(workRecords.size()))
                    .body(workRecords);

        } catch (IOException e) {
            // 处理文件操作异常
            return ResponseEntity.badRequest()
                    .body("文件处理失败: " + e.getMessage());
        } catch (Exception e) {
            // 处理其他异常
            return ResponseEntity.internalServerError()
                    .body("服务器内部错误: " + e.getMessage());
        }
    }

    /**
     * 处理文件夹中的聊天记录文件
     * 扫描指定文件夹中的所有聊天记录文件，解析并返回工作记录
     *
     * @param folderPath 包含聊天记录文件的文件夹路径
     * @return 解析出的工作记录列表（JSON格式）
     */
    @PostMapping("/process-folder")
    public ResponseEntity<?> processChatFolder(@RequestParam("folderPath") String folderPath) {
        try {
            // 1. 扫描文件夹中的聊天文件
            List<File> chatFiles = chatFileScanner.scanChatFiles(folderPath);

            // 2. 检查是否找到文件
            if (chatFiles.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("在指定文件夹中未找到聊天记录文件: " + folderPath);
            }

            // 3. 解析所有文件
            int totalMessages = 0;
            List<WorkRecord> allWorkRecords = new ArrayList<>();

            for (File file : chatFiles) {
                List<ChatMessage> messages = chatParserService.parseChatFile(file);
                totalMessages += messages.size();

                List<WorkRecord> workRecords = workRecordService.extractWorkRecords(messages);
                allWorkRecords.addAll(workRecords);
            }

            // 4. 返回工作记录和统计信息
            return ResponseEntity.ok()
                    .header("X-Folder-Path", folderPath)
                    .header("X-File-Count", String.valueOf(chatFiles.size()))
                    .header("X-Message-Count", String.valueOf(totalMessages))
                    .header("X-WorkRecord-Count", String.valueOf(allWorkRecords.size()))
                    .body(allWorkRecords);

        } catch (IllegalArgumentException e) {
            // 处理文件夹路径错误
            return ResponseEntity.badRequest()
                    .body("文件夹路径错误: " + e.getMessage());
        } catch (Exception e) {
            // 处理其他异常
            return ResponseEntity.internalServerError()
                    .body("处理文件夹失败: " + e.getMessage());
        }
    }

    /**
     * 导出工作记录为Excel文件
     * 处理指定文件夹中的聊天记录文件，并将工作记录导出为Excel格式
     *
     * @param folderPath 包含聊天记录文件的文件夹路径
     * @return Excel文件下载
     */
    /*
    @PostMapping("/export/excel")
    public ResponseEntity<?> exportToExcel(@RequestParam("folderPath") String folderPath) {
        try {
            // 1. 扫描文件夹中的聊天文件
            List<File> chatFiles = chatFileScanner.scanChatFiles(folderPath);

            // 2. 检查是否找到文件
            if (chatFiles.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("在指定文件夹中未找到聊天记录文件: " + folderPath);
            }

            // 3. 解析所有文件并提取工作记录
            List<WorkRecord> allWorkRecords = new ArrayList<>();

            for (File file : chatFiles) {
                List<ChatMessage> messages = chatParserService.parseChatFile(file);
                List<WorkRecord> workRecords = workRecordService.extractWorkRecords(messages);
                allWorkRecords.addAll(workRecords);
            }

            // 4. 检查是否找到工作记录
            if (allWorkRecords.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("未找到任何工作记录");
            }

            // 5. 生成Excel文件内容
            //byte[] excelData = workRecordService.exportToExcel(allWorkRecords);

            // 6. 创建文件资源
            //ByteArrayResource resource = new ByteArrayResource(excelData);

            // 7. 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=work-records.xlsx");
            headers.add(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

            // 8. 返回文件下载
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(excelData.length)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("导出Excel失败: " + e.getMessage());
        }
    }
*/
    /**
     * 导出工作记录为CSV文件
     * 处理指定文件夹中的聊天记录文件，并将工作记录导出为CSV格式
     *
     * @param folderPath 包含聊天记录文件的文件夹路径
     * @return CSV文件下载
     */
    @PostMapping("/export/csv")
    public ResponseEntity<?> exportToCsv(@RequestParam("folderPath") String folderPath) {
        try {
            // 1. 扫描文件夹中的聊天文件
            List<File> chatFiles = chatFileScanner.scanChatFiles(folderPath);

            // 2. 检查是否找到文件
            if (chatFiles.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("在指定文件夹中未找到聊天记录文件: " + folderPath);
            }

            // 3. 解析所有文件并提取工作记录
            List<WorkRecord> allWorkRecords = new ArrayList<>();

            for (File file : chatFiles) {
                List<ChatMessage> messages = chatParserService.parseChatFile(file);
                List<WorkRecord> workRecords = workRecordService.extractWorkRecords(messages);
                allWorkRecords.addAll(workRecords);
            }

            // 4. 检查是否找到工作记录
            if (allWorkRecords.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("未找到任何工作记录");
            }

            // 5. 生成CSV文件内容
            String csvContent = workRecordService.exportToCsv(allWorkRecords);
            byte[] csvData = csvContent.getBytes("UTF-8");

            // 6. 创建文件资源
            ByteArrayResource resource = new ByteArrayResource(csvData);

            // 7. 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=work-records.csv");
            headers.add(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8");

            // 8. 返回文件下载
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(csvData.length)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("导出CSV失败: " + e.getMessage());
        }
    }

    /**
     * 导出工作记录为文本文件
     * 处理指定文件夹中的聊天记录文件，并将工作记录导出为文本格式
     *
     * @param folderPath 包含聊天记录文件的文件夹路径
     * @return 文本文件下载
     */
    @PostMapping("/export/text")
    public ResponseEntity<?> exportToText(@RequestParam("folderPath") String folderPath) {
        try {
            // 1. 扫描文件夹中的聊天文件
            List<File> chatFiles = chatFileScanner.scanChatFiles(folderPath);

            // 2. 检查是否找到文件
            if (chatFiles.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("在指定文件夹中未找到聊天记录文件: " + folderPath);
            }

            // 3. 解析所有文件并提取工作记录
            List<WorkRecord> allWorkRecords = new ArrayList<>();

            for (File file : chatFiles) {
                List<ChatMessage> messages = chatParserService.parseChatFile(file);
                List<WorkRecord> workRecords = workRecordService.extractWorkRecords(messages);
                allWorkRecords.addAll(workRecords);
            }

            // 4. 检查是否找到工作记录
            if (allWorkRecords.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body("未找到任何工作记录");
            }

            // 5. 生成文本文件内容
            String textContent = workRecordService.exportToText(allWorkRecords);
            byte[] textData = textContent.getBytes("UTF-8");

            // 6. 创建文件资源
            ByteArrayResource resource = new ByteArrayResource(textData);

            // 7. 设置响应头
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=work-records.txt");
            headers.add(HttpHeaders.CONTENT_TYPE, "text/plain; charset=UTF-8");

            // 8. 返回文件下载
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(textData.length)
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("导出文本文件失败: " + e.getMessage());
        }
    }
}
