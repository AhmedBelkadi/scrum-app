package com.scrum.srumapp.sprintbacklog.domain.model;

import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SprintBacklog {
    private Long id;
    private String name;
    private Date startDate;
    private Date endDate;
    private Project project;
    private List<UserStory> userStories;
    private List<Task> tasks;
    private String status; // PLANNED, ACTIVE, CLOSED

    // No-arg constructor for MapStruct
    public SprintBacklog() {
        this.userStories = new ArrayList<>();
        this.tasks = new ArrayList<>();
        this.status = "PLANNED";
    }

    public SprintBacklog(String name, Date startDate, Date endDate) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("SprintBacklog name cannot be null or empty");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (startDate.after(endDate)) {
            throw new IllegalArgumentException("Start date must be before end date");
        }
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        this.userStories = new ArrayList<>();
        this.tasks = new ArrayList<>();
        this.status = "PLANNED";
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("SprintBacklog name cannot be null or empty");
        }
        this.name = name;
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

    public void setUserStories(List<UserStory> userStories) {
        this.userStories = userStories != null ? userStories : new ArrayList<>();
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks != null ? tasks : new ArrayList<>();
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public String getName() {
        return name;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public List<UserStory> getUserStories() {
        return userStories != null ? new ArrayList<>(userStories) : new ArrayList<>();
    }

    public List<Task> getTasks() {
        return tasks != null ? new ArrayList<>(tasks) : new ArrayList<>();
    }

    public String getStatus() {
        return status;
    }

    public void addUserStory(UserStory userStory) {
        if (userStory == null) {
            throw new IllegalArgumentException("UserStory cannot be null");
        }
        if (this.userStories == null) {
            this.userStories = new ArrayList<>();
        }
        if (!this.userStories.contains(userStory)) {
            this.userStories.add(userStory);
            userStory.setSprintBacklog(this);
        }
    }

    public void removeUserStory(UserStory userStory) {
        if (this.userStories != null && userStory != null) {
            this.userStories.remove(userStory);
            userStory.setSprintBacklog(null);
        }
    }

    public void addTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }
        if (this.tasks == null) {
            this.tasks = new ArrayList<>();
        }
        if (!this.tasks.contains(task)) {
            this.tasks.add(task);
        }
    }

    public void removeTask(Task task) {
        if (this.tasks != null && task != null) {
            this.tasks.remove(task);
        }
    }

    public boolean readyToStart() {
        if (userStories == null || userStories.isEmpty()) {
            throw new IllegalStateException("Cannot start Sprint Backlog without any user Stories.");
        }
        return true;
    }

    public void start() {
        if (!"PLANNED".equals(status)) {
            throw new IllegalStateException("Sprint can only be started if it is in PLANNED status");
        }
        readyToStart();
        this.status = "ACTIVE";
    }

    public boolean readyToClose() {
        if (userStories == null || userStories.isEmpty()) {
            return false;
        }
        for (UserStory userStory : userStories) {
            if (!userStory.isAllTasksDone()) {
                throw new IllegalStateException("Cannot close Sprint Backlog unless all user Stories have all Tasks DONE.");
            }
        }
        return true;
    }

    public void close() {
        if (!"ACTIVE".equals(status)) {
            throw new IllegalStateException("Sprint can only be closed if it is ACTIVE");
        }
        readyToClose();
        this.status = "CLOSED";
    }

    public boolean hasUserStories() {
        return this.userStories != null && !this.userStories.isEmpty();
    }

    public boolean hasTasks() {
        return this.tasks != null && !this.tasks.isEmpty();
    }
}
