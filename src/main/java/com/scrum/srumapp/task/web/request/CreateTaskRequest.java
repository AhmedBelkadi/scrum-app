package com.scrum.srumapp.task.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTaskRequest(
        @NotNull(message = "User Story ID is required")
        Long userStoryId,
        
        @NotBlank(message = "Task title is required")
        String title,
        
        String description
) {}
