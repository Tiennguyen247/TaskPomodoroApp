package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.PomodoroSession;

public class PomodoroSessionDAO {
    public boolean insertSession(PomodoroSession session) {
        String sql = "INSERT INTO pomodoro_sessions (task_id, mode, duration_minutes) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (session.getTaskId() != null) {
                stmt.setInt(1, session.getTaskId());
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            stmt.setString(2, session.getMode());
            stmt.setInt(3, session.getDurationMinutes());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error inserting pomodoro session: " + e.getMessage());
            return false;
        }
    }

    public List<PomodoroSession> getAllSessions() {
        List<PomodoroSession> sessions = new ArrayList<>();
        String sql = "SELECT id, task_id, mode, duration_minutes, completed_at " +
                "FROM pomodoro_sessions ORDER BY completed_at DESC, id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                sessions.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Error loading pomodoro sessions: " + e.getMessage());
        }
        return sessions;
    }

    public List<PomodoroSession> getSessionsByTaskId(int taskId) {
        List<PomodoroSession> sessions = new ArrayList<>();
        String sql = "SELECT id, task_id, mode, duration_minutes, completed_at " +
                "FROM pomodoro_sessions WHERE task_id = ? ORDER BY completed_at DESC, id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error loading pomodoro sessions by task: " + e.getMessage());
        }
        return sessions;
    }

    private PomodoroSession mapRow(ResultSet rs) throws SQLException {
        int rawTaskId = rs.getInt("task_id");
        Integer taskId = rs.wasNull() ? null : rawTaskId;
        return new PomodoroSession(
                rs.getInt("id"),
                taskId,
                rs.getString("mode"),
                rs.getInt("duration_minutes"),
                rs.getTimestamp("completed_at"));
    }
}