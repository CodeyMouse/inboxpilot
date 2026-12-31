package com.inboxpilot.gmail;

import com.inboxpilot.model.Email;

import java.time.LocalDateTime;
import java.util.List;

public class SampleEmailSource implements EmailSource {

    @Override
    public List<Email> fetchEmails() {
        LocalDateTime now = LocalDateTime.now();

        return List.of(
                new Email("1", "t1", "Sir <sir@uni.edu>",
                        "Urgent: Project report",
                        "Please submit the report by tomorrow.", now),
                new Email("2", "t2", "news@example.com",
                        "Weekly newsletter",
                        "Here are this week's articles.", now),
                new Email("3", "t3", "club@uni.edu",
                        "Workshop registration",
                        "Please register by Friday.", now),
                new Email("4", "t4", "friend@uni.edu",
                        "Group meeting",
                        "Can you reply with your free time?", now.minusDays(3)));
    }
}
