package timesheet.persistence;

import timesheet.model.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistence of timesheet data to/from files.
 * Uses a simple text-based format for storage.
 */
public class TimesheetStorage {
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + ".timesheet";
    private static final String ENTRIES_FILE = "entries.dat";
    private static final String PROJECTS_FILE = "projects.dat";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;

    public TimesheetStorage() {
        ensureDataDirectoryExists();
    }

    private void ensureDataDirectoryExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public void save(Timesheet timesheet) {
        saveEntries(timesheet.getEntries());
        saveProjects(timesheet.getProjects());
    }

    public Timesheet load() {
        Timesheet timesheet = new Timesheet();
        timesheet.setEntries(loadEntries());
        timesheet.setProjects(loadProjects());
        return timesheet;
    }

    private void saveEntries(List<TimeEntry> entries) {
        Path path = Paths.get(DATA_DIR, ENTRIES_FILE);
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(path))) {
            for (TimeEntry entry : entries) {
                writer.println(serializeEntry(entry));
            }
        } catch (IOException e) {
            System.err.println("Error saving entries: " + e.getMessage());
        }
    }

    private List<TimeEntry> loadEntries() {
        List<TimeEntry> entries = new ArrayList<>();
        Path path = Paths.get(DATA_DIR, ENTRIES_FILE);

        if (!Files.exists(path)) {
            return entries;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    TimeEntry entry = deserializeEntry(line);
                    if (entry != null) {
                        entries.add(entry);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading entries: " + e.getMessage());
        }

        return entries;
    }

    private void saveProjects(List<Project> projects) {
        Path path = Paths.get(DATA_DIR, PROJECTS_FILE);
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(path))) {
            for (Project project : projects) {
                writer.println(serializeProject(project));
            }
        } catch (IOException e) {
            System.err.println("Error saving projects: " + e.getMessage());
        }
    }

    private List<Project> loadProjects() {
        List<Project> projects = new ArrayList<>();
        Path path = Paths.get(DATA_DIR, PROJECTS_FILE);

        if (!Files.exists(path)) {
            return projects;
        }

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Project project = deserializeProject(line);
                    if (project != null) {
                        projects.add(project);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading projects: " + e.getMessage());
        }

        return projects;
    }

    // Serialization helpers
    private String serializeEntry(TimeEntry entry) {
        StringBuilder sb = new StringBuilder();
        sb.append(entry.getId()).append("|");
        sb.append(entry.getDate().format(DATE_FORMAT)).append("|");
        sb.append(entry.getHoursWorked()).append("|");
        sb.append(escapeField(entry.getProjectName())).append("|");
        sb.append(escapeField(entry.getDescription())).append("|");
        sb.append(entry.isBillable());
        return sb.toString();
    }

    private TimeEntry deserializeEntry(String line) {
        try {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 6) return null;

            TimeEntry entry = new TimeEntry();
            entry.setId(parts[0]);
            entry.setDate(LocalDate.parse(parts[1], DATE_FORMAT));
            entry.setHoursWorked(Double.parseDouble(parts[2]));
            entry.setProjectName(unescapeField(parts[3]));
            entry.setDescription(unescapeField(parts[4]));
            entry.setBillable(Boolean.parseBoolean(parts[5]));
            return entry;
        } catch (Exception e) {
            System.err.println("Error parsing entry: " + e.getMessage());
            return null;
        }
    }

    private String serializeProject(Project project) {
        StringBuilder sb = new StringBuilder();
        sb.append(project.getId()).append("|");
        sb.append(escapeField(project.getName())).append("|");
        sb.append(escapeField(project.getCode())).append("|");
        sb.append(escapeField(project.getDescription())).append("|");
        sb.append(escapeField(project.getClientName())).append("|");
        sb.append(project.isActive()).append("|");
        sb.append(project.getBudgetHours());
        return sb.toString();
    }

    private Project deserializeProject(String line) {
        try {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 7) return null;

            Project project = new Project();
            project.setId(parts[0]);
            project.setName(unescapeField(parts[1]));
            project.setCode(unescapeField(parts[2]));
            project.setDescription(unescapeField(parts[3]));
            project.setClientName(unescapeField(parts[4]));
            project.setActive(Boolean.parseBoolean(parts[5]));
            project.setBudgetHours(Double.parseDouble(parts[6]));
            return project;
        } catch (Exception e) {
            System.err.println("Error parsing project: " + e.getMessage());
            return null;
        }
    }

    private String escapeField(String field) {
        if (field == null) return "";
        return field.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n");
    }

    private String unescapeField(String field) {
        if (field == null || field.isEmpty()) return "";
        return field.replace("\\n", "\n").replace("\\|", "|").replace("\\\\", "\\");
    }

    public String getDataDirectory() {
        return DATA_DIR;
    }

    public void exportToCSV(String filePath, List<TimeEntry> entries) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("Date,Hours,Project,Description,Billable");
            for (TimeEntry entry : entries) {
                writer.printf("%s,%.2f,\"%s\",\"%s\",%s%n",
                    entry.getDate().format(DATE_FORMAT),
                    entry.getHoursWorked(),
                    entry.getProjectName().replace("\"", "\"\""),
                    entry.getDescription().replace("\"", "\"\""),
                    entry.isBillable());
            }
        }
    }
}
