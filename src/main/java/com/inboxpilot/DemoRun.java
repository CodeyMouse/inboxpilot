package com.inboxpilot;

import com.inboxpilot.agent.DeadlineAgent;
import com.inboxpilot.agent.PendingReplyAgent;
import com.inboxpilot.agent.PriorityAgent;
import com.inboxpilot.agent.SummaryAgent;
import com.inboxpilot.agent.TaskAgent;
import com.inboxpilot.gmail.EmailSource;
import com.inboxpilot.gmail.SampleEmailSource;
import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;
import com.inboxpilot.model.Task;
import com.inboxpilot.repository.TaskRepository;
import com.inboxpilot.service.Pipeline;
import com.inboxpilot.service.ReminderService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DemoRun {

    public static void main(String[] args) throws IOException, SQLException {
        Pipeline pipeline = new Pipeline(List.of(
                new SummaryAgent(),
                new TaskAgent(),
                new DeadlineAgent(),
                new PriorityAgent(Set.of("sir@uni.edu")),
                new PendingReplyAgent("me@uni.edu", Map.of())));

        EmailSource source = new SampleEmailSource();
        List<Email> emails = source.fetchEmails();
        TaskRepository repository = new TaskRepository();

        for (Email email : emails) {
            Analysis result = pipeline.run(email);
            System.out.println("Subject:  " + email.getSubject());
            System.out.println("Summary:  " + result.getSummary());
            System.out.println("Priority: " + result.getPriority() + " (" + result.getScore() + ")");
            System.out.println("Action:   " + result.isActionRequired());
            System.out.println("Deadline: " + result.getDeadline());
            System.out.println("Reasons:  " + result.getReasons());
            System.out.println();
            if (result.isActionRequired()) {
                repository.save(new Task(email.getId(), email.getSubject(), result.getDeadline()));
            }
        }

        System.out.println("Saved tasks: " + repository.findAll().size());
        new ReminderService()
                .reminders(repository.findAll())
                .forEach(System.out::println);
    }
}