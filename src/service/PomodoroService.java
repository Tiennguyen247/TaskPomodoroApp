package service;

import dao.PomodoroSessionDAO;
import dao.TaskDAO;
import javax.swing.Timer;
import model.PomodoroSession;

public class PomodoroService {
    public enum Mode {
        FOCUS("Focus", 25 * 60),
        SHORT_BREAK("Short Break", 5 * 60),
        LONG_BREAK("Long Break", 15 * 60);

        private final String label;
        private final int defaultSeconds;

        Mode(String label, int defaultSeconds) {
            this.label = label;
            this.defaultSeconds = defaultSeconds;
        }

        public String getLabel() {
            return label;
        }

        public int getDefaultSeconds() {
            return defaultSeconds;
        }

        public int getDefaultMinutes() {
            return defaultSeconds / 60;
        }
    }

    public interface Listener {
        void onTick(Mode mode, int remainingSeconds, boolean running);

        void onSessionCompleted(Mode completedMode, boolean taskUpdated);
    }

    private final TaskDAO taskDAO;
    private final PomodoroSessionDAO sessionDAO;
    private final Listener listener;
    private final Timer timer;

    private Mode currentMode = Mode.FOCUS;
    private int remainingSeconds = Mode.FOCUS.getDefaultSeconds();
    private boolean running = false;
    private Integer activeTaskId = null;

    public PomodoroService(TaskDAO taskDAO, Listener listener) {
        this.taskDAO = taskDAO;
        this.sessionDAO = new PomodoroSessionDAO();
        this.listener = listener;
        this.timer = new Timer(1000, e -> tick());
    }

    public void setActiveTaskId(Integer taskId) {
        this.activeTaskId = taskId;
    }

    public Mode getCurrentMode() {
        return currentMode;
    }

    public boolean isRunning() {
        return running;
    }

    public void setMode(Mode mode) {
        stop();
        this.currentMode = mode;
        this.remainingSeconds = mode.getDefaultSeconds();
        notifyTick();
    }

    public void start() {
        if (!running && remainingSeconds > 0) {
            running = true;
            timer.start();
            notifyTick();
        }
    }

    public void pause() {
        if (running) {
            running = false;
            timer.stop();
            notifyTick();
        }
    }

    public void stop() {
        running = false;
        timer.stop();
    }

    public void reset() {
        stop();
        this.remainingSeconds = currentMode.getDefaultSeconds();
        notifyTick();
    }

    public boolean recordManualFocusSession(Integer taskId) {
        if (taskId == null) {
            return false;
        }
        boolean taskUpdated = taskDAO.incrementPomodoro(taskId);
        if (taskUpdated) {
            sessionDAO.insertSession(new PomodoroSession(
                    taskId,
                    Mode.FOCUS.getLabel(),
                    Mode.FOCUS.getDefaultMinutes()));
        }
        return taskUpdated;
    }

    private void tick() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            notifyTick();
        }
        if (remainingSeconds <= 0) {
            stop();
            boolean updated = false;
            Integer loggedTaskId = (currentMode == Mode.FOCUS) ? activeTaskId : null;

            sessionDAO.insertSession(new PomodoroSession(
                    loggedTaskId,
                    currentMode.getLabel(),
                    currentMode.getDefaultMinutes()));

            if (currentMode == Mode.FOCUS && activeTaskId != null) {
                updated = taskDAO.incrementPomodoro(activeTaskId);
            }

            Mode finishedMode = currentMode;
            this.remainingSeconds = currentMode.getDefaultSeconds();
            notifyTick();
            if (listener != null) {
                listener.onSessionCompleted(finishedMode, updated);
            }
        }
    }

    private void notifyTick() {
        if (listener != null) {
            listener.onTick(currentMode, remainingSeconds, running);
        }
    }

    public static String formatSeconds(int totalSeconds) {
        int safeSeconds = Math.max(0, totalSeconds);
        int mins = safeSeconds / 60;
        int secs = safeSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }
}