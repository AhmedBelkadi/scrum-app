package com.scrum.srumapp.task.domain.model;

import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.userstory.domain.model.UserStory;

public class Task {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private UserStory userStory;
    private User assignedTo;

    // No-arg constructor for MapStruct
    public Task() {
    }

    public Task(String title, String description, UserStory userStory) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        
        if (userStory == null) {
            throw new IllegalArgumentException("Task must be associated with a UserStory");
        }
        
        this.title = title;
        this.description = description;
        this.userStory = userStory;
        this.status = TaskStatus.TO_DO;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public void setUserStory(UserStory userStory) {
        if (userStory == null) {
            throw new IllegalArgumentException("Task must be associated with a UserStory");
        }
        this.userStory = userStory;
    }

    public void setAssignedTo(User assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public UserStory getUserStory() {
        return userStory;
    }

    public User getAssignedTo() {
        return assignedTo;
    }

    public void markAsDone() {
        if (status == null || !status.equals(TaskStatus.IN_PROGRESS)) {
            throw new IllegalStateException("Cannot mark task as DONE unless it is IN_PROGRESS.");
        }
        this.status = TaskStatus.DONE;
    }

    public void markAsInProgress() {
        if (assignedTo == null) {
            throw new IllegalStateException("Cannot mark task as IN_PROGRESS unless it is assigned to a user.");
        }
        if (status != null && status.equals(TaskStatus.DONE)) {
            throw new IllegalStateException("Cannot mark task as IN_PROGRESS if it is already DONE.");
        }
        this.status = TaskStatus.IN_PROGRESS;
    }

    public void assignTo(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        this.assignedTo = user;
    }

    public boolean isAssigned() {
        return assignedTo != null;
    }
}
