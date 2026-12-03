# Task & Pomodoro Timer App

A desktop productivity application built with **Java SE (Swing)**, **JDBC**, and **MySQL** to manage tasks and track Pomodoro focus/break sessions.

## Features

- **Task Management (CRUD):** Add, update, delete, and view tasks with priority (`Low`, `Medium`, `High`), status (`Pending`, `In Progress`, `Completed`), target Pomodoros, and completed Pomodoros.
- **Pomodoro Timer:** Countdown timer supporting `Focus` (25m), `Short Break` (5m), and `Long Break` (15m) modes with `Start`, `Pause`, `Reset`, and manual `Complete Pomodoro (+1)` actions.
- **Session History & Persistence:** Automatically records completed sessions into MySQL (`pomodoro_sessions`) and links focus sessions to the selected task (`tasks`).

## Tech Stack

- **Language & UI:** Java SE, Java Swing
- **Database & Connectivity:** MySQL (XAMPP), JDBC (`mysql-connector-j`)
- **Architecture:** `model`, `dao`, `service`, `ui`, and `Main`

## Project Structure

```text
TaskPomodoroApp/
├── database/
│   └── schema.sql
├── lib/
│   └── mysql-connector-j-*.jar
├── src/
│   ├── dao/
│   │   ├── DatabaseConnection.java
│   │   ├── TaskDAO.java
│   │   └── PomodoroSessionDAO.java
│   ├── model/
│   │   ├── Task.java
│   │   └── PomodoroSession.java
│   ├── service/
│   │   └── PomodoroService.java
│   ├── ui/
│   │   └── MainFrame.java
│   └── Main.java
├── .gitignore
└── README.md
```
