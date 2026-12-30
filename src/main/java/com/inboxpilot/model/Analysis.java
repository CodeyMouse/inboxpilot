package com.inboxpilot.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Analysis {
    private String summary = "";
    private boolean actionRequired;
    private LocalDateTime deadline;   // null means no deadline found
    private int score;
    private final List<String> reasons = new ArrayList<>();

    public void setSummary(String summary) { this.summary = summary; }
    public void setActionRequired(boolean actionRequired) { this.actionRequired = actionRequired; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }

    public void addScore(int points, String reason) {
        score += points;
        reasons.add(reason);
    }

    public String getSummary() { return summary; }
    public boolean isActionRequired() { return actionRequired; }
    public LocalDateTime getDeadline() { return deadline; }
    public int getScore() { return score; }
    public List<String> getReasons() { return List.copyOf(reasons); }

    public String getPriority() {
        if (score >= 70) return "HIGH";
        if (score >= 40) return "MEDIUM";
        return "LOW";
    }
}