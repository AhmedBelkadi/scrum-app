package com.scrum.srumapp.task.web.response;

import com.scrum.srumapp.task.domain.model.TaskStatus;

public record CreateTaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Long userStoryId,
        Long assignedToUserId
) {}
