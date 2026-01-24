package com.scrum.srumapp.projectmember.domain.model;

import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.domain.model.UserRole;

import java.util.Date;
import java.util.Objects;

public class ProjectMember {
    private Long id;
    private User user;
    private Project project;
    private UserRole role;
    private Date joinedAt;

    // No-arg constructor for MapStruct and JPA
    public ProjectMember() {
        this.joinedAt = new Date();
    }

    public ProjectMember(User user, Project project, UserRole role) {
        this.user = Objects.requireNonNull(user, "User cannot be null");
        this.project = Objects.requireNonNull(project, "Project cannot be null");
        this.role = Objects.requireNonNull(role, "Role cannot be null");
        this.joinedAt = new Date();
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUser(User user) {
        this.user = Objects.requireNonNull(user, "User cannot be null");
    }

    public void setProject(Project project) {
        this.project = Objects.requireNonNull(project, "Project cannot be null");
    }

    public void setRole(UserRole role) {
        this.role = Objects.requireNonNull(role, "Role cannot be null");
    }

    public void setJoinedAt(Date joinedAt) {
        this.joinedAt = joinedAt != null ? joinedAt : new Date();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Project getProject() {
        return project;
    }

    public UserRole getRole() {
        return role;
    }

    public Date getJoinedAt() {
        return joinedAt;
    }

    public void changeRole(UserRole newRole) {
        if (newRole == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        this.role = newRole;
    }

    public boolean hasRole(UserRole role) {
        return this.role == role;
    }
}
