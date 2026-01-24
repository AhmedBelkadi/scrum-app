package com.scrum.srumapp.taskhistory.domain.model;

import java.util.Date;

public class TaskHistory {
    private Long id;
    private Long taskId;
    private String action; // CREATED, UPDATED, STATUS_CHANGED, ASSIGNED, UNASSIGNED
    private String fieldName; // Which field changed (e.g., "status", "title", "assignedTo")
    private String oldValue;
    private String newValue;
    private Long changedByUserId; // User who made the change
    private Date changedAt;

    // No-arg constructor for MapStruct
    public TaskHistory() {
    }

    public TaskHistory(Long taskId, String action, String fieldName, String oldValue, String newValue, Long changedByUserId) {
        this.taskId = taskId;
        this.action = action;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedByUserId = changedByUserId;
        this.changedAt = new Date();
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public void setChangedByUserId(Long changedByUserId) {
        this.changedByUserId = changedByUserId;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getTaskId() {
        return taskId;
    }

    public String getAction() {
        return action;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public Long getChangedByUserId() {
        return changedByUserId;
    }

    public Date getChangedAt() {
        return changedAt;
    }
}
