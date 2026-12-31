package com.inboxpilot.agent;

import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;

public class SummaryAgent implements Agent {

    private static final int MAX_LENGTH = 100;

    @Override
    public void process(Email email, Analysis result) {
        String body = email.getBody().strip().replaceAll("\\s+", " ");

        // Keep only the first sentence
        String summary = body.split("(?<=[.!?])\\s", 2)[0];

        if (summary.length() > MAX_LENGTH) {
            summary = summary.substring(0, MAX_LENGTH) + "...";
        }
        result.setSummary(summary);
    }
}
