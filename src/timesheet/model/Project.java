package timesheet.model;

import java.util.UUID;

/**
 * Represents a project that time can be logged against.
 */
public class Project {
    private String id;
    private String name;
    private String code;
    private String description;
    private String clientName;
    private boolean active;
    private double budgetHours;

    public Project() {
        this.id = UUID.randomUUID().toString();
        this.active = true;
    }

    public Project(String name, String code) {
        this();
        this.name = name;
        this.code = code;
    }

    public Project(String name, String code, String description, String clientName) {
        this(name, code);
        this.description = description;
        this.clientName = clientName;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public double getBudgetHours() {
        return budgetHours;
    }

    public void setBudgetHours(double budgetHours) {
        this.budgetHours = budgetHours;
    }

    @Override
    public String toString() {
        return name + " (" + code + ")";
    }
}
