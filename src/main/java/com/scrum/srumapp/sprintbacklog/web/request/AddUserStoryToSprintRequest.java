package com.scrum.srumapp.sprintbacklog.web.request;

public record AddUserStoryToSprintRequest(
        String title,
        String description,
        int priority
) {}
