package org.example.repository;
import org.example.model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {
    private final String url = "jdbc:mysql://localhost:3306/TaskManagementAPI";
    private final String user = "root";
    private final String password = "rootpass";

    public void save(Task task) throws SQLException {

        Connection conn = DriverManager.getConnection(url, user, password);
        String sql = "INSERT INTO tasks (title, description, priority, due_date, created_at) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setString(1, task.getTitle());
        ps.setString(2, task.getDescription());
        ps.setInt(3, task.getPriority());
        ps.setDate(4, java.sql.Date.valueOf(task.getDueDate()));
        ps.setTimestamp(5, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));

        ps.executeUpdate();

    }

    public List<Task> findAll() throws SQLException {
        List<Task> tasks = new ArrayList<>();

        Connection conn = DriverManager.getConnection(url, user, password);
        String sql = "SELECT * FROM tasks";
        PreparedStatement ps = conn.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Task task = new Task();
            task.setId(rs.getInt("id"));
            task.setTitle(rs.getString("title"));
            task.setDescription(rs.getString("description"));
            task.setPriority(rs.getInt("priority"));
            task.setDueDate(rs.getDate("due_date").toLocalDate());
            task.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

            tasks.add(task);
        }

        rs.close();
        ps.close();
        conn.close();

        return tasks;
    }

    public void deleteById(int id) throws SQLException {
        Connection conn = DriverManager.getConnection(url, user, password);
        String sql = "DELETE FROM tasks WHERE id= ?";
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setInt(1, id);
        ps.executeUpdate();

        ps.close();
        conn.close();
    }
}
