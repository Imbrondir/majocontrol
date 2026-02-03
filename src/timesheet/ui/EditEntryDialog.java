package timesheet.ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Dialog for editing time entries.
 */
public class EditEntryDialog extends JDialog {
    private JTextField dateField;
    private JTextField hoursField;
    private JComboBox<String> projectCombo;
    private JTextField descriptionField;
    private JCheckBox billableCheckbox;
    private boolean confirmed = false;

    public EditEntryDialog(Frame parent, List<String> projects,
                          String date, String hours, String project,
                          String description, boolean billable) {
        super(parent, "Edit Time Entry", true);
        initializeUI(projects, date, hours, project, description, billable);
    }

    private void initializeUI(List<String> projects, String date, String hours,
                             String project, String description, boolean billable) {
        setSize(400, 250);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Date
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        dateField = new JTextField(date, 15);
        formPanel.add(dateField, gbc);

        // Hours
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Hours:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        hoursField = new JTextField(hours, 15);
        formPanel.add(hoursField, gbc);

        // Project
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Project:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        projectCombo = new JComboBox<>();
        for (String p : projects) {
            projectCombo.addItem(p);
        }
        projectCombo.setSelectedItem(project);
        formPanel.add(projectCombo, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        descriptionField = new JTextField(description, 15);
        formPanel.add(descriptionField, gbc);

        // Billable
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        billableCheckbox = new JCheckBox("Billable", billable);
        formPanel.add(billableCheckbox, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveButton);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getDate() {
        return dateField.getText().trim();
    }

    public String getHours() {
        return hoursField.getText().trim();
    }

    public String getProject() {
        return (String) projectCombo.getSelectedItem();
    }

    public String getDescription() {
        return descriptionField.getText().trim();
    }

    public boolean isBillable() {
        return billableCheckbox.isSelected();
    }
}
