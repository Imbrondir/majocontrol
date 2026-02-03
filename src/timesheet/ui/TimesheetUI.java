package timesheet.ui;

import timesheet.model.TimeEntry;
import timesheet.service.TimesheetService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Main UI class for the Timesheet application.
 * Provides a graphical interface for managing time entries.
 */
public class TimesheetUI extends JFrame {
    private TimesheetService service;
    private JTable entriesTable;
    private DefaultTableModel tableModel;
    private JLabel totalHoursLabel;
    private JLabel weeklyHoursLabel;
    private JComboBox<String> projectCombo;
    private JTextField hoursField;
    private JTextField descriptionField;
    private JTextField dateField;
    private JCheckBox billableCheckbox;

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public TimesheetUI() {
        this.service = new TimesheetService();
        initializeUI();
        loadEntries();
    }

    private void initializeUI() {
        setTitle("Timesheet Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        // Main panel with border layout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel - Entry form
        mainPanel.add(createEntryFormPanel(), BorderLayout.NORTH);

        // Center panel - Entries table
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);

        // Bottom panel - Summary and actions
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel);

        // Menu bar
        setJMenuBar(createMenuBar());
    }

    private JPanel createEntryFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add Time Entry"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Date field
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Date:"), gbc);
        gbc.gridx = 1;
        dateField = new JTextField(LocalDate.now().format(DATE_FORMAT), 10);
        panel.add(dateField, gbc);

        // Hours field
        gbc.gridx = 2; gbc.gridy = 0;
        panel.add(new JLabel("Hours:"), gbc);
        gbc.gridx = 3;
        hoursField = new JTextField("1.0", 5);
        panel.add(hoursField, gbc);

        // Project combo
        gbc.gridx = 4; gbc.gridy = 0;
        panel.add(new JLabel("Project:"), gbc);
        gbc.gridx = 5;
        projectCombo = new JComboBox<>();
        refreshProjectCombo();
        panel.add(projectCombo, gbc);

        // Billable checkbox
        gbc.gridx = 6; gbc.gridy = 0;
        billableCheckbox = new JCheckBox("Billable", true);
        panel.add(billableCheckbox, gbc);

        // Description field
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5;
        descriptionField = new JTextField(30);
        panel.add(descriptionField, gbc);

        // Add button
        gbc.gridx = 6; gbc.gridwidth = 1;
        JButton addButton = new JButton("Add Entry");
        addButton.addActionListener(e -> addEntry());
        panel.add(addButton, gbc);

        return panel;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"Date", "Hours", "Project", "Description", "Billable", "ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        entriesTable = new JTable(tableModel);
        entriesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        entriesTable.getColumnModel().getColumn(5).setMinWidth(0);
        entriesTable.getColumnModel().getColumn(5).setMaxWidth(0);
        entriesTable.getColumnModel().getColumn(5).setWidth(0);

        // Double-click to edit
        entriesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelectedEntry();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(entriesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Time Entries"));
        return scrollPane;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Summary panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        totalHoursLabel = new JLabel("Today: 0.0 hours");
        weeklyHoursLabel = new JLabel("This Week: 0.0 hours");
        summaryPanel.add(totalHoursLabel);
        summaryPanel.add(Box.createHorizontalStrut(20));
        summaryPanel.add(weeklyHoursLabel);
        panel.add(summaryPanel, BorderLayout.WEST);

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton editButton = new JButton("Edit");
        editButton.addActionListener(e -> editSelectedEntry());
        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(e -> deleteSelectedEntry());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadEntries());

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.EAST);

        return panel;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem exportItem = new JMenuItem("Export to CSV...");
        exportItem.addActionListener(e -> exportToCSV());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        // View menu
        JMenu viewMenu = new JMenu("View");
        JMenuItem todayItem = new JMenuItem("Today's Entries");
        todayItem.addActionListener(e -> loadEntriesForToday());
        JMenuItem weekItem = new JMenuItem("This Week's Entries");
        weekItem.addActionListener(e -> loadEntriesForWeek());
        JMenuItem allItem = new JMenuItem("All Entries");
        allItem.addActionListener(e -> loadEntries());
        JMenuItem summaryItem = new JMenuItem("Weekly Summary");
        summaryItem.addActionListener(e -> showWeeklySummary());
        viewMenu.add(todayItem);
        viewMenu.add(weekItem);
        viewMenu.add(allItem);
        viewMenu.addSeparator();
        viewMenu.add(summaryItem);
        menuBar.add(viewMenu);

        // Projects menu
        JMenu projectsMenu = new JMenu("Projects");
        JMenuItem addProjectItem = new JMenuItem("Add Project...");
        addProjectItem.addActionListener(e -> addProject());
        JMenuItem manageProjectsItem = new JMenuItem("Manage Projects...");
        manageProjectsItem.addActionListener(e -> manageProjects());
        projectsMenu.add(addProjectItem);
        projectsMenu.add(manageProjectsItem);
        menuBar.add(projectsMenu);

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAbout());
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);

        return menuBar;
    }

    private void refreshProjectCombo() {
        projectCombo.removeAllItems();
        for (String projectName : service.getProjectNames()) {
            projectCombo.addItem(projectName);
        }
    }

    private void loadEntries() {
        loadEntries(service.getAllEntries());
    }

    private void loadEntriesForToday() {
        loadEntries(service.getEntriesForToday());
    }

    private void loadEntriesForWeek() {
        loadEntries(service.getEntriesForThisWeek());
    }

    private void loadEntries(List<TimeEntry> entries) {
        tableModel.setRowCount(0);
        for (TimeEntry entry : entries) {
            tableModel.addRow(new Object[]{
                entry.getDate().format(DATE_FORMAT),
                String.format("%.2f", entry.getHoursWorked()),
                entry.getProjectName(),
                entry.getDescription(),
                entry.isBillable() ? "Yes" : "No",
                entry.getId()
            });
        }
        updateSummary();
    }

    private void updateSummary() {
        double todayHours = service.getTotalHoursToday();
        double weeklyHours = service.getTotalHoursThisWeek();
        totalHoursLabel.setText(String.format("Today: %.2f hours", todayHours));
        weeklyHoursLabel.setText(String.format("This Week: %.2f hours", weeklyHours));
    }

    private void addEntry() {
        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim(), DATE_FORMAT);
            double hours = Double.parseDouble(hoursField.getText().trim());
            String project = (String) projectCombo.getSelectedItem();
            String description = descriptionField.getText().trim();

            if (project == null || project.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a project.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (hours <= 0 || hours > 24) {
                JOptionPane.showMessageDialog(this, "Hours must be between 0 and 24.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            TimeEntry entry = service.createEntry(date, hours, project, description);
            entry.setBillable(billableCheckbox.isSelected());
            service.save();

            loadEntries();
            descriptionField.setText("");
            hoursField.setText("1.0");

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid date format. Please use YYYY-MM-DD.",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Invalid hours format. Please enter a number.",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedEntry() {
        int selectedRow = entriesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an entry to edit.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String entryId = (String) tableModel.getValueAt(selectedRow, 5);
        String currentDate = (String) tableModel.getValueAt(selectedRow, 0);
        String currentHours = (String) tableModel.getValueAt(selectedRow, 1);
        String currentProject = (String) tableModel.getValueAt(selectedRow, 2);
        String currentDescription = (String) tableModel.getValueAt(selectedRow, 3);
        boolean currentBillable = "Yes".equals(tableModel.getValueAt(selectedRow, 4));

        EditEntryDialog dialog = new EditEntryDialog(this, service.getProjectNames(),
            currentDate, currentHours, currentProject, currentDescription, currentBillable);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                LocalDate date = LocalDate.parse(dialog.getDate(), DATE_FORMAT);
                double hours = Double.parseDouble(dialog.getHours());
                service.updateEntry(entryId, date, hours, dialog.getProject(),
                    dialog.getDescription(), dialog.isBillable());
                loadEntries();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error updating entry: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedEntry() {
        int selectedRow = entriesTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an entry to delete.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this entry?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String entryId = (String) tableModel.getValueAt(selectedRow, 5);
            service.deleteEntry(entryId);
            loadEntries();
        }
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export to CSV");
        fileChooser.setSelectedFile(new java.io.File("timesheet_export.csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                new timesheet.persistence.TimesheetStorage()
                    .exportToCSV(fileChooser.getSelectedFile().getAbsolutePath(),
                        service.getAllEntries());
                JOptionPane.showMessageDialog(this, "Export successful!",
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error exporting: " + e.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showWeeklySummary() {
        TimesheetService.TimesheetSummary summary = service.getWeeklySummary();
        StringBuilder sb = new StringBuilder();
        sb.append("Weekly Summary\n");
        sb.append("==============\n\n");
        sb.append(String.format("Period: %s to %s\n\n",
            summary.getStartDate().format(DATE_FORMAT),
            summary.getEndDate().format(DATE_FORMAT)));
        sb.append(String.format("Total Hours: %.2f\n", summary.getTotalHours()));
        sb.append(String.format("Billable Hours: %.2f\n\n", summary.getBillableHours()));
        sb.append("Hours by Project:\n");
        for (var entry : summary.getHoursByProject().entrySet()) {
            sb.append(String.format("  %s: %.2f hours\n", entry.getKey(), entry.getValue()));
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));

        JOptionPane.showMessageDialog(this, scrollPane, "Weekly Summary",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void addProject() {
        JTextField nameField = new JTextField();
        JTextField codeField = new JTextField();
        JTextField descField = new JTextField();
        JTextField clientField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Code:"));
        panel.add(codeField);
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Client:"));
        panel.add(clientField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Project",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String code = codeField.getText().trim();
            if (!name.isEmpty() && !code.isEmpty()) {
                service.createProject(name, code, descField.getText().trim(),
                    clientField.getText().trim());
                refreshProjectCombo();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Name and Code are required.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void manageProjects() {
        var projects = service.getAllProjects();
        StringBuilder sb = new StringBuilder();
        sb.append("Current Projects:\n\n");
        for (var project : projects) {
            sb.append(String.format("%s (%s) - %s\n",
                project.getName(), project.getCode(),
                project.isActive() ? "Active" : "Inactive"));
        }

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 200));

        JOptionPane.showMessageDialog(this, scrollPane, "Manage Projects",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "Timesheet Application\nVersion 1.0\n\nTrack your time efficiently!",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Use default look and feel
            }
            new TimesheetUI().setVisible(true);
        });
    }
}
