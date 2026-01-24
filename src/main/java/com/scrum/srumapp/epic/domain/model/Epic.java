package com.scrum.srumapp.epic.domain.model;

import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.ArrayList;
import java.util.List;

public class Epic {
    private Long id;
    private String title;
    private String description;
    private List<UserStory> userStories;

    // No-arg constructor for MapStruct
    public Epic() {
        this.userStories = new ArrayList<>();
    }

    public Epic(String title, String description) {
        this.title = title;
        this.description = description;
        this.userStories = new ArrayList<>();
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Epic title cannot be null or empty");
        }
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setUserStories(List<UserStory> userStories) {
        this.userStories = userStories != null ? userStories : new ArrayList<>();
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
        }
    }

    public void removeUserStory(UserStory userStory) {
        if (this.userStories != null && userStory != null) {
            this.userStories.remove(userStory);
        }
    }

    public boolean hasUserStories() {
        return this.userStories != null && !this.userStories.isEmpty();
    }
}
