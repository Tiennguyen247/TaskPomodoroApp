CREATE DATABASE IF NOT EXISTS task_pomodoro_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE task_pomodoro_db;

CREATE TABLE IF NOT EXISTS tasks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'Medium',
    status VARCHAR(20) NOT NULL DEFAULT 'Pending',
    pomodoro_target INT NOT NULL DEFAULT 4,
    pomodoros_completed INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pomodoro_sessions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    task_id INT NULL,
    mode VARCHAR(20) NOT NULL DEFAULT 'Focus',
    duration_minutes INT NOT NULL DEFAULT 25,
    completed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pomodoro_task
        FOREIGN KEY (task_id) REFERENCES tasks(id)
        ON DELETE SET NULL
);