package com.inboxpilot;

import com.inboxpilot.agent.DeadlineAgent;
import com.inboxpilot.agent.PriorityAgent;
import com.inboxpilot.agent.TaskAgent;
import com.inboxpilot.model.Analysis;
import com.inboxpilot.model.Email;
import com.inboxpilot.service.Pipeline;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class DemoRun {

    public static void main(String[] args) {
        Pipeline pipeline = new Pipeline(List.of(
                new TaskAgent(),
                new DeadlineAgent(),
                new PriorityAgent(Set.of("sir@uni.edu"))));

        List<Email> emails = List.of(
                new Email("1", "t1", "Sir <sir@uni.edu>",
                        "Urgent: Project report",
                        "Please submit the report by tomorrow.",
                        LocalDateTime.now()),
                new Email("2", "t2", "news@example.com",
                        "Weekly newsletter",
                        "Here are this week's articles.",
                        LocalDateTime.now()));

        for (Email email : emails) {
            Analysis result = pipeline.run(email);
            System.out.println("Subject:  " + email.getSubject());
            System.out.println("Priority: " + result.getPriority() + " (" + result.getScore() + ")");
            System.out.println("Action:   " + result.isActionRequired());
            System.out.println("Deadline: " + result.getDeadline());
            System.out.println("Reasons:  " + result.getReasons());
            System.out.println();
        }
    }
}