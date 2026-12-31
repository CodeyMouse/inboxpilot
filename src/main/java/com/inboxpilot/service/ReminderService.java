package com.inboxpilot.service;

import com.inboxpilot.model.Task;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class ReminderService {

    public List<String> reminders(List<Task> tasks) {
        LocalDateTime limit = LocalDateTime.now().plusDays(2);

        return tasks.stream()
                .filter(t -> !t.isDone() && t.getDeadline() != null)
                .filter(t -> t.getDeadline().isBefore(limit))
                .sorted(Comparator.comparing(Task::getDeadline))
                .map(t -> (t.isOverdue() ? "OVERDUE: " : "DUE SOON: ")
                        + t.getTitle() + " (" + t.getDeadline().toLocalDate() + ")")
                .toList();
    }
}
