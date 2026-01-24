package com.scrum.srumapp.productbacklog.domain.model;

import com.scrum.srumapp.epic.domain.model.Epic;
import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.ArrayList;
import java.util.List;

public class ProductBacklog {
    private Long id;
    private String name;
    private Project project;
    private List<Epic> epics;
    private List<UserStory> userStories;

    // No-arg constructor for MapStruct
    public ProductBacklog() {
        this.epics = new ArrayList<>();
        this.userStories = new ArrayList<>();
    }

    public ProductBacklog(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("ProductBacklog name cannot be null or empty");
        }
        this.name = name;
        this.epics = new ArrayList<>();
        this.userStories = new ArrayList<>();
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("ProductBacklog name cannot be null or empty");
        }
        this.name = name;
    }

    public void setEpics(List<Epic> epics) {
        this.epics = epics != null ? epics : new ArrayList<>();
    }

    public void setUserStories(List<UserStory> userStories) {
        this.userStories = userStories != null ? userStories : new ArrayList<>();
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Project getProject() {
        return project;
    }

    public List<Epic> getEpics() {
        return epics != null ? new ArrayList<>(epics) : new ArrayList<>();
    }

    public List<UserStory> getUserStories() {
        return userStories != null ? new ArrayList<>(userStories) : new ArrayList<>();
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
            userStory.setProductBacklog(this);
        }
    }

    public void removeUserStory(UserStory userStory) {
        if (this.userStories != null && userStory != null) {
            this.userStories.remove(userStory);
            userStory.setProductBacklog(null);
        }
    }

    public void addEpic(Epic epic) {
        if (epic == null) {
            throw new IllegalArgumentException("Epic cannot be null");
        }
        if (this.epics == null) {
            this.epics = new ArrayList<>();
        }
        if (!this.epics.contains(epic)) {
            this.epics.add(epic);
        }
    }

    public void removeEpic(Epic epic) {
        if (this.epics != null && epic != null) {
            this.epics.remove(epic);
        }
    }

    public boolean hasUserStories() {
        return this.userStories != null && !this.userStories.isEmpty();
    }

    public boolean hasEpics() {
        return this.epics != null && !this.epics.isEmpty();
    }
}
