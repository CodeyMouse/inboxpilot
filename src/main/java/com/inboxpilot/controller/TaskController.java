package com.inboxpilot.controller;

import com.inboxpilot.model.Task;
import com.inboxpilot.repository.TaskRepository;
import com.inboxpilot.service.ReminderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskRepository repository;
    private final ReminderService reminderService = new ReminderService();

    public TaskController() throws SQLException {
        repository = new TaskRepository();
    }

    @GetMapping("/tasks")
    public List<Task> tasks(@AuthenticationPrincipal OidcUser user) throws SQLException {
        return repository.findAll(user.getSubject());
    }

    @GetMapping("/reminders")
    public List<String> reminders(@AuthenticationPrincipal OidcUser user) throws SQLException {
        return reminderService.reminders(repository.findAll(user.getSubject()));
    }

    @PostMapping("/tasks/{emailId}/done")
    public void done(@PathVariable String emailId,
                     @AuthenticationPrincipal OidcUser user) throws SQLException {
        repository.markDone(user.getSubject(), emailId);
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("header", token.getHeaderName(), "token", token.getToken());
    }
}
