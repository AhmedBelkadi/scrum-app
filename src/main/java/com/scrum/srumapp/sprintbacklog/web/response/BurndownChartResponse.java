package com.scrum.srumapp.sprintbacklog.web.response;

import java.util.Date;

public record BurndownChartResponse(
        Long sprintId,
        String sprintName,
        String status,
        Date startDate,
        Date endDate,
        Date currentDate,
        int totalTasks,
        int remainingTasks,
        int completedTasks,
        int inProgressTasks,
        int toDoTasks,
        int totalDays,
        int daysElapsed,
        int daysRemaining,
        int idealRemainingTasks,
        double completionPercentage,
        double idealCompletionPercentage
) {}
