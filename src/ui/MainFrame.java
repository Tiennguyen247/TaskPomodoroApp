package ui;

import dao.PomodoroSessionDAO;
import dao.TaskDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import model.PomodoroSession;
import model.Task;
import service.PomodoroService;
import service.PomodoroService.Mode;

public class MainFrame extends JFrame implements PomodoroService.Listener {
    private final TaskDAO taskDAO = new TaskDAO();
    private final PomodoroSessionDAO sessionDAO = new PomodoroSessionDAO();
    private final PomodoroService pomodoroService;

    private final DefaultTableModel taskTableModel;
    private final DefaultTableModel sessionTableModel;
    private final JTable taskTable;
    private final JTable sessionTable;

    private final JTextField txtTitle = new JTextField(18);
    private final JComboBox<String> cboPriority = new JComboBox<>(new String[] { "Low", "Medium", "High" });
    private final JComboBox<String> cboStatus = new JComboBox<>(new String[] { "Pending", "In Progress", "Completed" });
    private final JTextField txtTargetPomodoros = new JTextField("4", 8);

    private final JComboBox<Mode> cboMode = new JComboBox<>(Mode.values());
    private final JLabel lblTimerDisplay = new JLabel("25:00", SwingConstants.CENTER);
    private final JLabel lblSelectedTask = new JLabel("Selected Task: None");
    private final JButton btnStart = new JButton("Start");
    private final JButton btnPause = new JButton("Pause");
    private final JButton btnReset = new JButton("Reset");
    private final JButton btnCompleteNow = new JButton("Complete Pomodoro (+1)");

    private Integer selectedTaskId = null;

    public MainFrame() {
        setTitle("Task & Pomodoro Timer - Java Swing + JDBC");
        setSize(1120, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        taskTableModel = new DefaultTableModel(
                new Object[] { "ID", "Title", "Priority", "Status", "Completed", "Target" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(taskTableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sessionTableModel = new DefaultTableModel(
                new Object[] { "Session ID", "Task ID", "Mode", "Duration (mins)", "Completed At" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sessionTable = new JTable(sessionTableModel);
        sessionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        pomodoroService = new PomodoroService(taskDAO, this);

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildCenterSplitPane(), BorderLayout.CENTER);
        add(buildRightPanel(), BorderLayout.EAST);

        attachListeners();
        refreshTasks(null);
        loadAllSessions();
        updateButtonStates(false);
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Controls"));

        JButton btnRefresh = new JButton("Refresh Tasks");
        JButton btnViewAllSessions = new JButton("View All Sessions");

        btnRefresh.addActionListener(e -> refreshTasks(selectedTaskId));
        btnViewAllSessions.addActionListener(e -> loadAllSessions());

        panel.add(btnRefresh);
        panel.add(btnViewAllSessions);
        panel.add(lblSelectedTask);
        return panel;
    }

    private JSplitPane buildCenterSplitPane() {
        JScrollPane taskScrollPane = new JScrollPane(taskTable);
        taskScrollPane.setBorder(BorderFactory.createTitledBorder("Task List"));

        JScrollPane sessionScrollPane = new JScrollPane(sessionTable);
        sessionScrollPane.setBorder(BorderFactory.createTitledBorder("Session History"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, taskScrollPane, sessionScrollPane);
        splitPane.setDividerLocation(340);
        return splitPane;
    }

    private JPanel buildRightPanel() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setPreferredSize(new Dimension(370, 0));
        container.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        gbc.gridy = 0;
        container.add(buildPomodoroPanel(), gbc);

        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.NORTH;
        container.add(buildTaskFormPanel(), gbc);

        return container;
    }

    private JPanel buildPomodoroPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Pomodoro Timer"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTimerDisplay.setFont(new Font("Monospaced", Font.BOLD, 36));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Mode:"), gbc);

        gbc.gridx = 1;
        panel.add(cboMode, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(lblTimerDisplay, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        btnRow.add(btnStart);
        btnRow.add(btnPause);
        btnRow.add(btnReset);

        gbc.gridy = 2;
        panel.add(btnRow, gbc);

        gbc.gridy = 3;
        panel.add(btnCompleteNow, gbc);

        return panel;
    }

    private JPanel buildTaskFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Task Form (CRUD)"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtTitle, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Priority:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(cboPriority, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(cboStatus, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        panel.add(new JLabel("Pomodoro Target:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(txtTargetPomodoros, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> handleAddTask());
        btnUpdate.addActionListener(e -> handleUpdateTask());
        btnDelete.addActionListener(e -> handleDeleteTask());
        btnClear.addActionListener(e -> {
            clearSelectionAndForm();
            loadAllSessions();
        });

        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(btnRow, gbc);

        return panel;
    }

    private void attachListeners() {
        taskTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = taskTable.getSelectedRow();
            if (row >= 0) {
                selectedTaskId = (Integer) taskTableModel.getValueAt(row, 0);
                String title = String.valueOf(taskTableModel.getValueAt(row, 1));
                txtTitle.setText(title);
                cboPriority.setSelectedItem(String.valueOf(taskTableModel.getValueAt(row, 2)));
                cboStatus.setSelectedItem(String.valueOf(taskTableModel.getValueAt(row, 3)));
                txtTargetPomodoros.setText(String.valueOf(taskTableModel.getValueAt(row, 5)));
                lblSelectedTask.setText("Selected Task: #" + selectedTaskId + " - " + title);
                pomodoroService.setActiveTaskId(selectedTaskId);
                loadSessionsForTask(selectedTaskId);
            }
        });

        cboMode.addActionListener(e -> {
            Mode chosen = (Mode) cboMode.getSelectedItem();
            if (chosen != null) {
                pomodoroService.setMode(chosen);
                updateButtonStates(false);
            }
        });

        btnStart.addActionListener(e -> {
            pomodoroService.start();
            updateButtonStates(true);
        });

        btnPause.addActionListener(e -> {
            pomodoroService.pause();
            updateButtonStates(false);
        });

        btnReset.addActionListener(e -> {
            pomodoroService.reset();
            updateButtonStates(false);
        });

        btnCompleteNow.addActionListener(e -> {
            if (selectedTaskId == null) {
                showWarn("Please select a task first.");
                return;
            }
            if (pomodoroService.recordManualFocusSession(selectedTaskId)) {
                int completedTaskId = selectedTaskId;
                refreshTasks(completedTaskId);
                loadSessionsForTask(completedTaskId);
                showInfo("Completed 1 Pomodoro for Task #" + completedTaskId + ".");
            } else {
                showWarn("Failed to record Pomodoro session.");
            }
        });
    }

    private void handleAddTask() {
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) {
            showWarn("Task title cannot be empty.");
            return;
        }
        int target;
        try {
            target = Integer.parseInt(txtTargetPomodoros.getText().trim());
            if (target <= 0) {
                showWarn("Pomodoro target must be greater than 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            showWarn("Invalid Pomodoro target.");
            return;
        }

        Task task = new Task(title, (String) cboPriority.getSelectedItem(), target);
        task.setStatus((String) cboStatus.getSelectedItem());
        if (taskDAO.insertTask(task)) {
            showInfo("Task added successfully.");
            clearSelectionAndForm();
            refreshTasks(null);
            loadAllSessions();
        } else {
            showWarn("Failed to add task.");
        }
    }

    private void handleUpdateTask() {
        if (selectedTaskId == null) {
            showWarn("Please select a task from the table to update.");
            return;
        }
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) {
            showWarn("Task title cannot be empty.");
            return;
        }
        int target;
        try {
            target = Integer.parseInt(txtTargetPomodoros.getText().trim());
            if (target <= 0) {
                showWarn("Pomodoro target must be greater than 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            showWarn("Invalid Pomodoro target.");
            return;
        }

        Task task = new Task();
        task.setId(selectedTaskId);
        task.setTitle(title);
        task.setPriority((String) cboPriority.getSelectedItem());
        task.setStatus((String) cboStatus.getSelectedItem());
        task.setPomodoroTarget(target);

        if (taskDAO.updateTask(task)) {
            showInfo("Task updated successfully.");
            refreshTasks(selectedTaskId);
        } else {
            showWarn("Failed to update task.");
        }
    }

    private void handleDeleteTask() {
        if (selectedTaskId == null) {
            showWarn("Please select a task from the table to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete task #" + selectedTaskId + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (taskDAO.deleteTask(selectedTaskId)) {
                showInfo("Task deleted.");
                clearSelectionAndForm();
                refreshTasks(null);
                loadAllSessions();
            } else {
                showWarn("Failed to delete task.");
            }
        }
    }

    private void clearSelectionAndForm() {
        selectedTaskId = null;
        pomodoroService.setActiveTaskId(null);
        taskTable.clearSelection();
        lblSelectedTask.setText("Selected Task: None");
        txtTitle.setText("");
        cboPriority.setSelectedIndex(1);
        cboStatus.setSelectedIndex(0);
        txtTargetPomodoros.setText("4");
    }

    private void refreshTasks(Integer keepId) {
        List<Task> tasks = taskDAO.getAllTasks();
        taskTableModel.setRowCount(0);
        for (Task t : tasks) {
            taskTableModel.addRow(new Object[] {
                    t.getId(),
                    t.getTitle(),
                    t.getPriority(),
                    t.getStatus(),
                    t.getPomodorosCompleted(),
                    t.getPomodoroTarget()
            });
        }
        if (keepId != null) {
            for (int i = 0; i < taskTableModel.getRowCount(); i++) {
                Integer id = (Integer) taskTableModel.getValueAt(i, 0);
                if (id.equals(keepId)) {
                    taskTable.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    private void loadAllSessions() {
        renderSessions(sessionDAO.getAllSessions());
    }

    private void loadSessionsForTask(int taskId) {
        renderSessions(sessionDAO.getSessionsByTaskId(taskId));
    }

    private void renderSessions(List<PomodoroSession> sessions) {
        sessionTableModel.setRowCount(0);
        for (PomodoroSession s : sessions) {
            sessionTableModel.addRow(new Object[] {
                    s.getId(),
                    s.getTaskId() == null ? "Standalone" : s.getTaskId(),
                    s.getMode(),
                    s.getDurationMinutes(),
                    s.getCompletedAt()
            });
        }
    }

    private void updateButtonStates(boolean isRunning) {
        btnStart.setEnabled(!isRunning);
        btnPause.setEnabled(isRunning);
        cboMode.setEnabled(!isRunning);
    }

    @Override
    public void onTick(Mode mode, int remainingSeconds, boolean running) {
        lblTimerDisplay.setText(PomodoroService.formatSeconds(remainingSeconds));
        updateButtonStates(running);
    }

    @Override
    public void onSessionCompleted(Mode completedMode, boolean taskUpdated) {
        updateButtonStates(false);
        if (completedMode == Mode.FOCUS) {
            if (taskUpdated && selectedTaskId != null) {
                int completedTaskId = selectedTaskId;
                refreshTasks(completedTaskId);
                loadSessionsForTask(completedTaskId);
                showInfo("Focus session finished! Pomodoro count and history updated.");
            } else {
                loadAllSessions();
                showInfo("Focus session finished and saved to history!");
            }
        } else {
            if (selectedTaskId != null) {
                loadSessionsForTask(selectedTaskId);
            } else {
                loadAllSessions();
            }
            showInfo(completedMode.getLabel() + " finished! Ready for next session.");
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
}