package com.inboxpilot.repository;

import com.inboxpilot.model.Task;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    private static final String URL = "jdbc:sqlite:inboxpilot.db";

    public TaskRepository() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL);
             Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS tasks ("
                    + "email_id TEXT PRIMARY KEY, title TEXT, "
                    + "deadline TEXT, done INTEGER)");
        }
    }

    public void save(Task task) throws SQLException {
        String sql = "INSERT OR IGNORE INTO tasks VALUES (?, ?, ?, ?)";
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, task.getEmailId());
            p.setString(2, task.getTitle());
            p.setString(3, task.getDeadline() == null ? null : task.getDeadline().toString());
            p.setInt(4, task.isDone() ? 1 : 0);
            p.executeUpdate();
        }
    }

    public List<Task> findAll() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(URL);
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT * FROM tasks")) {
            while (r.next()) {
                String deadline = r.getString("deadline");
                Task task = new Task(r.getString("email_id"), r.getString("title"),
                        deadline == null ? null : LocalDateTime.parse(deadline));
                if (r.getInt("done") == 1) task.markDone();
                tasks.add(task);
            }
        }
        return tasks;
    }

    public void markDone(String emailId) throws SQLException {
        try (Connection c = DriverManager.getConnection(URL);
             PreparedStatement p = c.prepareStatement(
                     "UPDATE tasks SET done = 1 WHERE email_id = ?")) {
            p.setString(1, emailId);
            p.executeUpdate();
        }
    }
}
