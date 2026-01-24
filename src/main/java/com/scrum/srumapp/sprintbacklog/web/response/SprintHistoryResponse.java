package com.scrum.srumapp.sprintbacklog.web.response;

import java.util.Date;

public record SprintHistoryResponse(
        Long sprintId,
        String sprintName,
        Date startDate,
        Date endDate,
        int durationDays,
        int totalUserStories,
        int completedUserStories,
        int totalStoryPoints,
        int completedStoryPoints,
        int totalTasks,
        int completedTasks,
        int velocity,
        int velocityInStoryPoints,
        Long projectId
) {}
