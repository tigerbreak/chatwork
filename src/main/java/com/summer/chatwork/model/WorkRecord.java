package com.summer.chatwork.model;

import java.time.LocalDateTime;

public class WorkRecord {
    private String requester;     // 提出人 (姓名 + 工号)
    private LocalDateTime requestTime; // 请求时间

    private String question;      // 问题内容
    private String source;        // 来源

    // 构造方法
    public WorkRecord() {}

    public WorkRecord(String requester, LocalDateTime requestTime, String question, String source) {
        this.requester = requester;
        this.requestTime = requestTime;
        this.question = question;
        this.source = source;
    }

    // Getter和Setter方法
    public String getRequester() { return requester; }
    public void setRequester(String requester) { this.requester = requester; }

    public LocalDateTime getRequestTime() { return requestTime; }
    public void setRequestTime(LocalDateTime requestTime) { this.requestTime = requestTime; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    @Override
    public String toString() {
        return "WorkRecord{" +
                "requester='" + requester + '\'' +
                ", requestTime=" + requestTime +
                ", question='" + question + '\'' +
                ", source='" + source + '\'' +
                '}';
    }
}
