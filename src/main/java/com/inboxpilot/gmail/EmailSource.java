package com.inboxpilot.gmail;

import com.inboxpilot.model.Email;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface EmailSource {
    List<Email> fetchEmails() throws IOException;

    default String myAddress() throws IOException { return "me@uni.edu"; }

    default Map<String, LocalDateTime> myLastReplies() throws IOException { return Map.of(); }
}
