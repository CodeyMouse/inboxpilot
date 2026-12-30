package com.inboxpilot.agent;

import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public class PriorityAgent implements Agent {

    private static final Pattern URGENT_WORDS = Pattern.compile(
            "\\b(urgent|asap|immediately|important)\\b",
            Pattern.CASE_INSENSITIVE);

    private final Set<String> importantSenders;   // lowercase email addresses

    public PriorityAgent(Set<String> importantSenders) {
        this.importantSenders = Set.copyOf(importantSenders);
    }

    @Override
    public void process(Email email, Analysis result) {
        String text = email.getSubject() + " " + email.getBody();

        if (URGENT_WORDS.matcher(text).find()) {
            result.addScore(20, "Marked as urgent or important");
        }

        if (importantSenders.contains(addressOf(email.getSender()))) {
            result.addScore(20, "From an important sender");
        }
    }

    // Turns "Sir <sir@uni.edu>" into "sir@uni.edu"
    private String addressOf(String sender) {
        int start = sender.lastIndexOf('<');
        int end = sender.lastIndexOf('>');
        String address = (start >= 0 && end > start)
                ? sender.substring(start + 1, end)
                : sender;
        return address.trim().toLowerCase(Locale.ROOT);
    }
}