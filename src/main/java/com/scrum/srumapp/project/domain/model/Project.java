package com.scrum.srumapp.project.domain.model;

import java.util.Date;
import java.util.Objects;

public class Project {
    private Long id;
    private String name;
    private String description;
    private Date startDate;
    private Date endDate;
    private String status; // PLANNED, ACTIVE, COMPLETED, CANCELLED
    private Integer sprintDurationDays; // Default sprint duration in days (e.g., 14 for 2-week sprints)

    // No-arg constructor for MapStruct
    public Project() {
        this.status = "PLANNED";
        this.sprintDurationDays = 14; // Default 2-week sprints
    }

    public Project(String name, String description, Date startDate, Date endDate) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        if (name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.description = description;
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (startDate.after(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = "PLANNED";
        this.sprintDurationDays = 14; // Default 2-week sprints
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStartDate(Date startDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date cannot be null");
        }
        if (endDate != null && startDate.after(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        this.startDate = startDate;
    }

    public void setEndDate(Date endDate) {
        if (endDate == null) {
            throw new IllegalArgumentException("End date cannot be null");
        }
        if (startDate != null && startDate.after(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        this.endDate = endDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setSprintDurationDays(Integer sprintDurationDays) {
        if (sprintDurationDays != null && sprintDurationDays <= 0) {
            throw new IllegalArgumentException("Sprint duration must be positive");
        }
        this.sprintDurationDays = sprintDurationDays;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public String getStatus() {
        return status;
    }

    public void activate() {
        if (!"PLANNED".equals(status)) {
            throw new IllegalStateException("Project can only be activated if it is in PLANNED status");
        }
        this.status = "ACTIVE";
    }

    public void complete() {
        if (!"ACTIVE".equals(status)) {
            throw new IllegalStateException("Project can only be completed if it is in ACTIVE status");
        }
        this.status = "COMPLETED";
    }

    public void cancel() {
        if ("COMPLETED".equals(status)) {
            throw new IllegalStateException("Cannot cancel a completed project");
        }
        this.status = "CANCELLED";
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    public boolean isCancelled() {
        return "CANCELLED".equals(status);
    }

    public Integer getSprintDurationDays() {
        return sprintDurationDays;
    }
}
