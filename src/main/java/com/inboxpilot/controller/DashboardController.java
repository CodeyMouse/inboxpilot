package com.inboxpilot.controller;

import com.inboxpilot.agent.*;
import com.inboxpilot.gmail.EmailSource;
import com.inboxpilot.gmail.GmailEmailSource;
import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;
import com.inboxpilot.model.Task;
import com.inboxpilot.repository.TaskRepository;
import com.inboxpilot.service.Pipeline;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
public class DashboardController {

    public record EmailView(String subject, String sender, String summary,
                            String priority, int score, LocalDateTime deadline,
                            List<String> reasons) {}

    private final EmailSource source = new GmailEmailSource();
    private final TaskRepository repository;

    public DashboardController() throws SQLException {
        repository = new TaskRepository();
    }

    @GetMapping("/api/emails")
    public List<EmailView> emails() throws IOException, SQLException {
        Pipeline pipeline = new Pipeline(List.of(
                new SummaryAgent(),
                new TaskAgent(),
                new DeadlineAgent(),
                new PriorityAgent(Set.of("sir@uni.edu")),
                new PendingReplyAgent(source.myAddress(), source.myLastReplies())));

        List<EmailView> views = new ArrayList<>();

        for (Email email : source.fetchEmails()) {
            Analysis a = pipeline.run(email);
            if (a.isActionRequired()) {
                repository.save(new Task(email.getId(), email.getSubject(), a.getDeadline()));
            }
            views.add(new EmailView(email.getSubject(), email.getSender(),
                    a.getSummary(), a.getPriority(), a.getScore(),
                    a.getDeadline(), a.getReasons()));
        }

        views.sort(Comparator.comparingInt(EmailView::score).reversed());
        return views;
    }
}
