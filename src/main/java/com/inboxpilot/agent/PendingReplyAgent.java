package com.inboxpilot.agent;

import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class PendingReplyAgent implements Agent {

    private static final Pattern REPLY_WORDS = Pattern.compile(
            "\\b(reply|respond|let me know|get back to me|can you|could you)\\b",
            Pattern.CASE_INSENSITIVE);

    private final String myAddress;
    private final Map<String, LocalDateTime> myLastReplies;   // threadId -> time

    public PendingReplyAgent(String myAddress, Map<String, LocalDateTime> myLastReplies) {
        this.myAddress = myAddress.toLowerCase(Locale.ROOT);
        this.myLastReplies = Map.copyOf(myLastReplies);
    }

    @Override
    public void process(Email email, Analysis result) {
        String sender = email.getSender().toLowerCase(Locale.ROOT);
        if (sender.contains(myAddress) || sender.contains("no-reply")
                || sender.contains("noreply")) return;

        if (!REPLY_WORDS.matcher(email.getSubject() + " " + email.getBody()).find()) return;

        LocalDateTime replied = myLastReplies.get(email.getThreadId());
        if (replied != null && replied.isAfter(email.getSentAt())) return;

        if (email.getSentAt().isBefore(LocalDateTime.now().minusDays(2))) {
            result.addScore(20, "Waiting for your reply for over 2 days");
        }
    }
}
