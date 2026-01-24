package com.scrum.srumapp.userstoryhistory.domain.model;

import java.util.Date;

public class UserStoryHistory {
    private Long id;
    private Long userStoryId;
    private String action; // CREATED, UPDATED, STATUS_CHANGED, MOVED_TO_SPRINT, REMOVED_FROM_SPRINT
    private String fieldName;
    private String oldValue;
    private String newValue;
    private Long changedByUserId;
    private Date changedAt;

    // No-arg constructor for MapStruct
    public UserStoryHistory() {
    }

    public UserStoryHistory(Long userStoryId, String action, String fieldName, String oldValue, String newValue, Long changedByUserId) {
        this.userStoryId = userStoryId;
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

    public void setUserStoryId(Long userStoryId) {
        this.userStoryId = userStoryId;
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

    public Long getUserStoryId() {
        return userStoryId;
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
