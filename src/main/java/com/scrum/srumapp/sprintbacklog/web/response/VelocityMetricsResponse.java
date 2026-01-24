package com.scrum.srumapp.sprintbacklog.web.response;

public record VelocityMetricsResponse(
        Long projectId,
        int totalSprints,
        double averageVelocity,
        int minVelocity,
        int maxVelocity,
        int minVelocityInStoryPoints,
        double maxVelocityInStoryPoints,
        double averageVelocityInStoryPoints,
        double standardDeviation,
        double standardDeviationInStoryPoints,
        int lastSprintVelocity,
        double lastSprintVelocityInStoryPoints
) {}
