package model;

public class Task {
    private int id;
    private String title;
    private String priority;
    private String status;
    private int pomodoroTarget;
    private int pomodorosCompleted;

    public Task() {
    }

    public Task(String title, String priority, int pomodoroTarget) {
        this.title = title;
        this.priority = priority;
        this.status = "Pending";
        this.pomodoroTarget = pomodoroTarget;
        this.pomodorosCompleted = 0;
    }

    public Task(int id, String title, String priority, String status,
            int pomodoroTarget, int pomodorosCompleted) {
        this.id = id;
        this.title = title;
        this.priority = priority;
        this.status = status;
        this.pomodoroTarget = pomodoroTarget;
        this.pomodorosCompleted = pomodorosCompleted;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPomodoroTarget() {
        return pomodoroTarget;
    }

    public void setPomodoroTarget(int pomodoroTarget) {
        this.pomodoroTarget = pomodoroTarget;
    }

    public int getPomodorosCompleted() {
        return pomodorosCompleted;
    }

    public void setPomodorosCompleted(int pomodorosCompleted) {
        this.pomodorosCompleted = pomodorosCompleted;
    }
}