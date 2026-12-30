package com.inboxpilot.model;

import java.time.LocalDateTime;

public class Email {
    private final String id;
    private final String threadId;
    private final String sender;
    private final String subject;
    private final String body;
    private final LocalDateTime sentAt;

    public Email(String id, String threadId, String sender,
                 String subject, String body, LocalDateTime sentAt) {
        this.id = id;
        this.threadId = threadId;
        this.sender = sender;
        this.subject = subject;
        this.body = body;
        this.sentAt = sentAt;
    }

    public String getId() { return id; }
    public String getThreadId() { return threadId; }
    public String getSender() { return sender; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public LocalDateTime getSentAt() { return sentAt; }
}