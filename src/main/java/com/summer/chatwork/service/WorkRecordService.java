package com.summer.chatwork.service;
import com.summer.chatwork.model.ChatMessage;
import com.summer.chatwork.model.WorkRecord;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
@Service
public class WorkRecordService {
    // 定义工作请求的关键词模式
    // 这些模式用于识别消息中是否包含工作请求
    private static final Pattern WORK_REQUEST_PATTERNS =
            Pattern.compile("(可以帮我|能帮我|请帮忙|麻烦你|帮忙|帮我|需要|请求|想要|请协助).*?(吗|一下|好吗|行吗|可以吗|谢谢|感谢|拜托|了)");

    /**
     * 从聊天消息中提取工作记录
     * 这是主要的业务方法，接收聊天消息列表，返回工作记录列表
     *
     * @param messages 解析出的聊天消息列表
     * @return 提取出的工作记录列表
     */
    public List<WorkRecord> extractWorkRecords(List<ChatMessage> messages) {
        // 创建空列表用于存储工作记录
        List<WorkRecord> workRecords = new ArrayList<>();

        // 遍历所有聊天消息
        for (ChatMessage message : messages) {
            // 检查每条消息是否为工作请求
            if (isWorkRequest(message)) {
                // 如果是工作请求，则创建工作记录对象
                WorkRecord record = createWorkRecord(message);
                // 将工作记录添加到结果列表
                workRecords.add(record);
            }
        }

        // 返回提取出的工作记录
        return workRecords;
    }

    /**
     * 判断消息是否为工作请求
     * 这是核心的业务逻辑，决定哪些消息应该被提取为工作记录
     *
     * @param message 聊天消息对象
     * @return 如果是工作请求返回true，否则返回false
     */
    private boolean isWorkRequest(ChatMessage message) {
        // 获取消息内容
        String content = message.getContent();

        // 检查消息内容是否包含工作请求模式
        Matcher matcher = WORK_REQUEST_PATTERNS.matcher(content);
        boolean isRequest = matcher.find();

        // 返回判断结果
        return isRequest;
    }

    /**
     * 创建工作记录对象
     * 将聊天消息转换为工作记录格式
     *
     * @param message 聊天消息对象
     * @return 工作记录对象
     */
    private WorkRecord createWorkRecord(ChatMessage message) {
        // 创建新的工作记录对象
        WorkRecord record = new WorkRecord();

        // 设置提出人信息（姓名 + 工号）
        record.setRequester(message.getSenderName() + "(" + message.getSenderId() + ")");

        // 设置请求时间
        record.setRequestTime(message.getTimestamp());

        // 设置问题内容
        record.setQuestion(message.getContent());

        // 设置来源信息（文件名）
        record.setSource("文件: " + message.getSourceFile());

        // 返回创建的工作记录
        return record;
    }

    /**
     * 导出工作记录为CSV格式
     * 这是一个实用方法，用于将工作记录列表转换为CSV格式的字符串
     *
     * @param workRecords 工作记录列表
     * @return CSV格式的字符串
     */
    public String exportToCsv(List<WorkRecord> workRecords) {
        // 创建StringBuilder用于高效构建CSV内容
        StringBuilder csvBuilder = new StringBuilder();

        // 添加CSV表头
        csvBuilder.append("提出人,工号,时间,问题,来源\n");

        // 遍历所有工作记录
        for (WorkRecord record : workRecords) {
            // 从"姓名(工号)"格式中分离姓名和工号
            String requester = record.getRequester();
            String name = requester.substring(0, requester.indexOf('('));
            String id = requester.substring(requester.indexOf('(') + 1, requester.indexOf(')'));

            // 处理问题内容中的特殊字符（引号需要转义）
            String question = record.getQuestion().replace("\"", "\"\"");

            // 构建CSV行
            csvBuilder.append(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"\n",
                    name, id, record.getRequestTime(), question, record.getSource()));
        }

        // 返回CSV字符串
        return csvBuilder.toString();
    }

    /**
     * 导出工作记录为简单文本格式
     * 这是一个实用方法，用于将工作记录列表转换为易读的文本格式
     *
     * @param workRecords 工作记录列表
     * @return 文本格式的工作记录
     */
    public String exportToText(List<WorkRecord> workRecords) {
        // 创建StringBuilder用于高效构建文本内容
        StringBuilder textBuilder = new StringBuilder();

        // 添加标题
        textBuilder.append("工作记录汇总\n");
        textBuilder.append("=".repeat(50)).append("\n\n");

        // 遍历所有工作记录
        int count = 1;
        for (WorkRecord record : workRecords) {
            // 添加记录编号
            textBuilder.append("记录 ").append(count++).append(":\n");

            // 添加提出人信息
            textBuilder.append("提出人: ").append(record.getRequester()).append("\n");

            // 添加请求时间
            textBuilder.append("时间: ").append(record.getRequestTime()).append("\n");

            // 添加问题内容（保留原始格式）
            textBuilder.append("问题: ").append(record.getQuestion()).append("\n");

            // 添加来源信息
            textBuilder.append("来源: ").append(record.getSource()).append("\n");

            // 添加分隔线
            textBuilder.append("-".repeat(50)).append("\n\n");
        }

        // 添加统计信息
        textBuilder.append("总计: ").append(workRecords.size()).append(" 条工作记录\n");

        // 返回文本字符串
        return textBuilder.toString();
    }
}
