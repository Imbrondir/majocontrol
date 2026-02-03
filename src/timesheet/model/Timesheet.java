package timesheet.model;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Represents a timesheet containing multiple time entries.
 * Provides methods to manage and query time entries.
 */
public class Timesheet {
    private List<TimeEntry> entries;
    private List<Project> projects;
    private Employee employee;

    public Timesheet() {
        this.entries = new ArrayList<>();
        this.projects = new ArrayList<>();
    }

    public Timesheet(Employee employee) {
        this();
        this.employee = employee;
    }

    // Entry management
    public void addEntry(TimeEntry entry) {
        if (employee != null) {
            entry.setEmployeeId(employee.getId());
        }
        entries.add(entry);
    }

    public void removeEntry(TimeEntry entry) {
        entries.remove(entry);
    }

    public void removeEntry(String entryId) {
        entries.removeIf(e -> e.getId().equals(entryId));
    }

    public TimeEntry getEntry(String entryId) {
        return entries.stream()
                .filter(e -> e.getId().equals(entryId))
                .findFirst()
                .orElse(null);
    }

    public List<TimeEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    // Project management
    public void addProject(Project project) {
        projects.add(project);
    }

    public void removeProject(Project project) {
        projects.remove(project);
    }

    public List<Project> getProjects() {
        return new ArrayList<>(projects);
    }

    public List<Project> getActiveProjects() {
        return projects.stream()
                .filter(Project::isActive)
                .collect(Collectors.toList());
    }

    // Query methods
    public List<TimeEntry> getEntriesForDate(LocalDate date) {
        return entries.stream()
                .filter(e -> e.getDate().equals(date))
                .collect(Collectors.toList());
    }

    public List<TimeEntry> getEntriesForWeek(LocalDate anyDayInWeek) {
        WeekFields weekFields = WeekFields.of(Locale.getDefault());
        int targetWeek = anyDayInWeek.get(weekFields.weekOfWeekBasedYear());
        int targetYear = anyDayInWeek.getYear();

        return entries.stream()
                .filter(e -> {
                    int entryWeek = e.getDate().get(weekFields.weekOfWeekBasedYear());
                    int entryYear = e.getDate().getYear();
                    return entryWeek == targetWeek && entryYear == targetYear;
                })
                .collect(Collectors.toList());
    }

    public List<TimeEntry> getEntriesForProject(String projectName) {
        return entries.stream()
                .filter(e -> e.getProjectName().equals(projectName))
                .collect(Collectors.toList());
    }

    public List<TimeEntry> getEntriesForDateRange(LocalDate startDate, LocalDate endDate) {
        return entries.stream()
                .filter(e -> !e.getDate().isBefore(startDate) && !e.getDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    // Summary methods
    public double getTotalHours() {
        return entries.stream()
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();
    }

    public double getTotalHoursForDate(LocalDate date) {
        return getEntriesForDate(date).stream()
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();
    }

    public double getTotalHoursForWeek(LocalDate anyDayInWeek) {
        return getEntriesForWeek(anyDayInWeek).stream()
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();
    }

    public double getTotalHoursForProject(String projectName) {
        return getEntriesForProject(projectName).stream()
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();
    }

    public double getTotalBillableHours() {
        return entries.stream()
                .filter(TimeEntry::isBillable)
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();
    }

    // Getters and Setters
    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public void setEntries(List<TimeEntry> entries) {
        this.entries = entries;
    }

    public void setProjects(List<Project> projects) {
        this.projects = projects;
    }

    @Override
    public String toString() {
        return String.format("Timesheet[%d entries, %.2f total hours]",
                entries.size(), getTotalHours());
    }
}
