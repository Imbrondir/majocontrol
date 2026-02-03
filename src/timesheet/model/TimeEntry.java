package timesheet.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Represents a single time entry in the timesheet.
 * Contains information about when work was done, for how long, and on what project.
 */
public class TimeEntry {
    private String id;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private double hoursWorked;
    private String projectId;
    private String projectName;
    private String description;
    private String employeeId;
    private boolean billable;

    public TimeEntry() {
        this.id = UUID.randomUUID().toString();
        this.date = LocalDate.now();
        this.billable = true;
    }

    public TimeEntry(LocalDate date, double hoursWorked, String projectName, String description) {
        this();
        this.date = date;
        this.hoursWorked = hoursWorked;
        this.projectName = projectName;
        this.description = description;
    }

    public TimeEntry(LocalDate date, LocalTime startTime, LocalTime endTime,
                     String projectName, String description) {
        this();
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.projectName = projectName;
        this.description = description;
        calculateHoursWorked();
    }

    private void calculateHoursWorked() {
        if (startTime != null && endTime != null) {
            long minutes = java.time.Duration.between(startTime, endTime).toMinutes();
            this.hoursWorked = minutes / 60.0;
        }
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
        calculateHoursWorked();
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
        calculateHoursWorked();
    }

    public double getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(double hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public boolean isBillable() {
        return billable;
    }

    public void setBillable(boolean billable) {
        this.billable = billable;
    }

    @Override
    public String toString() {
        return String.format("TimeEntry[%s: %s - %.2f hours on %s]",
            date, projectName, hoursWorked, description);
    }
}
