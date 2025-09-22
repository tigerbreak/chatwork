package com.summer.chatwork.model;

import java.time.LocalDateTime;

public class ChatMessage {

    private String senderName;    // 发送人姓名
    private String senderId;      // 发送人工号
    private String content;       // 消息内容
    private LocalDateTime timestamp; // 消息时间
    private boolean isWorkRequest; // 是否为工作请求
    private String sourceFile;    // 来源文件

    // 构造方法
    public ChatMessage() {}

    public ChatMessage(String senderName, String senderId, LocalDateTime timestamp,
                       String content, String sourceFile) {
        this.senderName = senderName;
        this.senderId = senderId;
        this.timestamp = timestamp;
        this.content = content;
        this.sourceFile = sourceFile;
    }

    // Getter和Setter方法
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public boolean isWorkRequest() { return isWorkRequest; }
    public void setWorkRequest(boolean workRequest) { isWorkRequest = workRequest; }

    public String getSourceFile() { return sourceFile; }
    public void setSourceFile(String sourceFile) { this.sourceFile = sourceFile; }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "senderName='" + senderName + '\'' +
                ", senderId='" + senderId + '\'' +
                ", timestamp=" + timestamp +
                ", content='" + content + '\'' +
                ", isWorkRequest=" + isWorkRequest +
                ", sourceFile='" + sourceFile + '\'' +
                '}';
    }

}
