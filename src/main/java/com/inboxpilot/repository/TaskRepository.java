package com.inboxpilot.repository;

import com.inboxpilot.model.Task;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class TaskRepository {
    private static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:sqlite:inboxpilot.db");

    public TaskRepository() throws SQLException {
        update("CREATE TABLE IF NOT EXISTS tasks (user_id TEXT, email_id TEXT, "
             + "title TEXT, deadline TEXT, done INTEGER, PRIMARY KEY (user_id, email_id))");
    }

    public void save(String userId, Task t) throws SQLException {
        update("INSERT INTO tasks VALUES (?, ?, ?, ?, 0) ON CONFLICT DO NOTHING", userId, t.getEmailId(),
                t.getTitle(), t.getDeadline() == null ? null : t.getDeadline().toString());
    }

    public void markDone(String userId, String emailId) throws SQLException {
        update("UPDATE tasks SET done = 1 WHERE user_id = ? AND email_id = ?", userId, emailId);
    }

    public List<Task> findAll(String userId) throws SQLException {
        List<Task> tasks = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement p = c.prepareStatement("SELECT * FROM tasks WHERE user_id = ?")) {
            p.setString(1, userId);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    String d = r.getString("deadline");
                    Task task = new Task(r.getString("email_id"), r.getString("title"),
                            d == null ? null : LocalDateTime.parse(d));
                    if (r.getInt("done") == 1) task.markDone();
                    tasks.add(task);
                }
            }
        }
        return tasks;
    }

    private void update(String sql, String... values) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) p.setString(i + 1, values[i]);
            p.executeUpdate();
        }
    }
}
