package timesheet.service;

import timesheet.model.*;
import timesheet.persistence.TimesheetStorage;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class providing business logic for timesheet operations.
 */
public class TimesheetService {
    private Timesheet timesheet;
    private TimesheetStorage storage;

    public TimesheetService() {
        this.storage = new TimesheetStorage();
        this.timesheet = storage.load();
        initializeDefaultProjects();
    }

    private void initializeDefaultProjects() {
        if (timesheet.getProjects().isEmpty()) {
            timesheet.addProject(new Project("General", "GEN", "General work tasks", "Internal"));
            timesheet.addProject(new Project("Development", "DEV", "Software development", "Internal"));
            timesheet.addProject(new Project("Meetings", "MTG", "Meetings and calls", "Internal"));
            timesheet.addProject(new Project("Training", "TRN", "Training and learning", "Internal"));
            timesheet.addProject(new Project("Administrative", "ADM", "Administrative tasks", "Internal"));
            save();
        }
    }

    // Time entry operations
    public TimeEntry createEntry(LocalDate date, double hours, String projectName, String description) {
        TimeEntry entry = new TimeEntry(date, hours, projectName, description);
        timesheet.addEntry(entry);
        save();
        return entry;
    }

    public void updateEntry(String entryId, LocalDate date, double hours,
                           String projectName, String description, boolean billable) {
        TimeEntry entry = timesheet.getEntry(entryId);
        if (entry != null) {
            entry.setDate(date);
            entry.setHoursWorked(hours);
            entry.setProjectName(projectName);
            entry.setDescription(description);
            entry.setBillable(billable);
            save();
        }
    }

    public void deleteEntry(String entryId) {
        timesheet.removeEntry(entryId);
        save();
    }

    public List<TimeEntry> getAllEntries() {
        return timesheet.getEntries();
    }

    public List<TimeEntry> getEntriesForToday() {
        return timesheet.getEntriesForDate(LocalDate.now());
    }

    public List<TimeEntry> getEntriesForThisWeek() {
        return timesheet.getEntriesForWeek(LocalDate.now());
    }

    public List<TimeEntry> getEntriesForDate(LocalDate date) {
        return timesheet.getEntriesForDate(date);
    }

    public List<TimeEntry> getEntriesForDateRange(LocalDate start, LocalDate end) {
        return timesheet.getEntriesForDateRange(start, end);
    }

    // Project operations
    public Project createProject(String name, String code, String description, String clientName) {
        Project project = new Project(name, code, description, clientName);
        timesheet.addProject(project);
        save();
        return project;
    }

    public List<Project> getAllProjects() {
        return timesheet.getProjects();
    }

    public List<Project> getActiveProjects() {
        return timesheet.getActiveProjects();
    }

    public List<String> getProjectNames() {
        return timesheet.getProjects().stream()
                .map(Project::getName)
                .collect(Collectors.toList());
    }

    // Summary and reporting
    public double getTotalHoursToday() {
        return timesheet.getTotalHoursForDate(LocalDate.now());
    }

    public double getTotalHoursThisWeek() {
        return timesheet.getTotalHoursForWeek(LocalDate.now());
    }

    public double getTotalHoursForDate(LocalDate date) {
        return timesheet.getTotalHoursForDate(date);
    }

    public double getTotalHoursForDateRange(LocalDate start, LocalDate end) {
        return timesheet.getEntriesForDateRange(start, end).stream()
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();
    }

    public Map<String, Double> getHoursByProject() {
        return timesheet.getEntries().stream()
                .collect(Collectors.groupingBy(
                        TimeEntry::getProjectName,
                        Collectors.summingDouble(TimeEntry::getHoursWorked)
                ));
    }

    public Map<String, Double> getHoursByProjectForDateRange(LocalDate start, LocalDate end) {
        return timesheet.getEntriesForDateRange(start, end).stream()
                .collect(Collectors.groupingBy(
                        TimeEntry::getProjectName,
                        Collectors.summingDouble(TimeEntry::getHoursWorked)
                ));
    }

    public Map<LocalDate, Double> getDailyHoursForWeek(LocalDate anyDayInWeek) {
        LocalDate weekStart = anyDayInWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Map<LocalDate, Double> dailyHours = new LinkedHashMap<>();

        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            dailyHours.put(day, timesheet.getTotalHoursForDate(day));
        }

        return dailyHours;
    }

    public TimesheetSummary getWeeklySummary() {
        return getWeeklySummary(LocalDate.now());
    }

    public TimesheetSummary getWeeklySummary(LocalDate anyDayInWeek) {
        LocalDate weekStart = anyDayInWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);

        List<TimeEntry> weekEntries = timesheet.getEntriesForDateRange(weekStart, weekEnd);

        double totalHours = weekEntries.stream()
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();

        double billableHours = weekEntries.stream()
                .filter(TimeEntry::isBillable)
                .mapToDouble(TimeEntry::getHoursWorked)
                .sum();

        Map<String, Double> hoursByProject = weekEntries.stream()
                .collect(Collectors.groupingBy(
                        TimeEntry::getProjectName,
                        Collectors.summingDouble(TimeEntry::getHoursWorked)
                ));

        return new TimesheetSummary(weekStart, weekEnd, totalHours, billableHours, hoursByProject);
    }

    // Persistence
    public void save() {
        storage.save(timesheet);
    }

    public void reload() {
        this.timesheet = storage.load();
    }

    /**
     * Inner class representing a timesheet summary.
     */
    public static class TimesheetSummary {
        private LocalDate startDate;
        private LocalDate endDate;
        private double totalHours;
        private double billableHours;
        private Map<String, Double> hoursByProject;

        public TimesheetSummary(LocalDate startDate, LocalDate endDate,
                               double totalHours, double billableHours,
                               Map<String, Double> hoursByProject) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.totalHours = totalHours;
            this.billableHours = billableHours;
            this.hoursByProject = hoursByProject;
        }

        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public double getTotalHours() { return totalHours; }
        public double getBillableHours() { return billableHours; }
        public Map<String, Double> getHoursByProject() { return hoursByProject; }
    }
}
