package com.inboxpilot.controller;

import com.inboxpilot.model.Task;
import com.inboxpilot.repository.TaskRepository;
import com.inboxpilot.service.ReminderService;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskRepository repository;
    private final ReminderService reminderService = new ReminderService();

    public TaskController() throws SQLException {
        repository = new TaskRepository();
    }

    @GetMapping("/tasks")
    public List<Task> tasks() throws SQLException {
        return repository.findAll();
    }

    @GetMapping("/reminders")
    public List<String> reminders() throws SQLException {
        return reminderService.reminders(repository.findAll());
    }

    @PostMapping("/tasks/{emailId}/done")
    public void done(@PathVariable String emailId) throws SQLException {
        repository.markDone(emailId);
    }
}
