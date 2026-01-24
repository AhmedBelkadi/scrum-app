package com.scrum.srumapp.task.web.request;

import com.scrum.srumapp.task.domain.model.TaskStatus;

public record UpdateTaskStatusRequest(
        TaskStatus newStatus
) {}
