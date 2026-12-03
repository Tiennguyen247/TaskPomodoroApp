package model;

import java.sql.Timestamp;

public class PomodoroSession {
    private int id;
    private Integer taskId;
    private String mode;
    private int durationMinutes;
    private Timestamp completedAt;

    public PomodoroSession() {
    }

    public PomodoroSession(Integer taskId, String mode, int durationMinutes) {
        this.taskId = taskId;
        this.mode = mode;
        this.durationMinutes = durationMinutes;
    }

    public PomodoroSession(int id, Integer taskId, String mode, int durationMinutes, Timestamp completedAt) {
        this.id = id;
        this.taskId = taskId;
        this.mode = mode;
        this.durationMinutes = durationMinutes;
        this.completedAt = completedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }
}