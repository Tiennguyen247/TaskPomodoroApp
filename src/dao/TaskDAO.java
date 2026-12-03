package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Task;

public class TaskDAO {
    public boolean insertTask(Task task) {
        String sql = "INSERT INTO tasks (title, priority, status, pomodoro_target, pomodoros_completed) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getPriority());
            stmt.setString(3, task.getStatus());
            stmt.setInt(4, task.getPomodoroTarget());
            stmt.setInt(5, task.getPomodorosCompleted());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error inserting task: " + e.getMessage());
            return false;
        }
    }

    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT id, title, priority, status, pomodoro_target, pomodoros_completed " +
                "FROM tasks ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        rs.getInt("pomodoro_target"),
                        rs.getInt("pomodoros_completed")));
            }
        } catch (SQLException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
        return tasks;
    }

    public boolean updateTask(Task task) {
        String sql = "UPDATE tasks SET title = ?, priority = ?, status = ?, pomodoro_target = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getPriority());
            stmt.setString(3, task.getStatus());
            stmt.setInt(4, task.getPomodoroTarget());
            stmt.setInt(5, task.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error updating task: " + e.getMessage());
            return false;
        }
    }

    public boolean incrementPomodoro(int taskId) {
        String sql = "UPDATE tasks SET pomodoros_completed = pomodoros_completed + 1, " +
                "status = CASE WHEN pomodoros_completed + 1 >= pomodoro_target THEN 'Completed' ELSE 'In Progress' END "
                +
                "WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error incrementing pomodoro count: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteTask(int taskId) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting task: " + e.getMessage());
            return false;
        }
    }
}