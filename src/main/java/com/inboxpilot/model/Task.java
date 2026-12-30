package com.inboxpilot.model;

import java.time.LocalDateTime;

public class Task {
    private final String emailId;
    private final String title;
    private final LocalDateTime deadline;   // null means no deadline
    private boolean done;

    public Task(String emailId, String title, LocalDateTime deadline) {
        this.emailId = emailId;
        this.title = title;
        this.deadline = deadline;
    }

    public void markDone() { done = true; }

    public boolean isOverdue() {
        return !done && deadline != null && deadline.isBefore(LocalDateTime.now());
    }

    public String getEmailId() { return emailId; }
    public String getTitle() { return title; }
    public LocalDateTime getDeadline() { return deadline; }
    public boolean isDone() { return done; }
}