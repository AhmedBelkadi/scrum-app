package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class GetTeamVelocityMetricsUseCase {
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;
    private final TaskRepositoryPort taskRepositoryPort;

    public GetTeamVelocityMetricsUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort,
            TaskRepositoryPort taskRepositoryPort
    ) {
        this.sprintBacklogRepositoryPort = sprintBacklogRepositoryPort;
        this.taskRepositoryPort = taskRepositoryPort;
    }

    public VelocityMetrics execute(Long projectId) {
        // Get all closed sprints, optionally filtered by project
        List<SprintBacklog> allClosedSprints = sprintBacklogRepositoryPort.findByStatus("CLOSED");
        
        List<SprintBacklog> closedSprints = projectId != null
                ? allClosedSprints.stream()
                    .filter(sprint -> sprint.getProject() != null && sprint.getProject().getId().equals(projectId))
                    .collect(Collectors.toList())
                : allClosedSprints;

        if (closedSprints.isEmpty()) {
            return new VelocityMetrics(
                    projectId,
                    0,
                    0.0,
                    0,
                    0,
                    0,
                    0.0,
                    0.0,
                    0.0,
                    0,
                    0,
                    0.0
            );
        }

        // Calculate velocities for each sprint
        List<Integer> velocities = new java.util.ArrayList<>();
        List<Integer> velocitiesInStoryPoints = new java.util.ArrayList<>();

        for (SprintBacklog sprint : closedSprints) {
            List<UserStory> userStories = sprint.getUserStories();
            
            int completedUserStories = 0;
            int completedStoryPoints = 0;

            for (UserStory userStory : userStories) {
                if ("DONE".equals(userStory.getStatus())) {
                    completedUserStories++;
                    completedStoryPoints += userStory.getPriority();
                }
            }

            velocities.add(completedUserStories);
            velocitiesInStoryPoints.add(completedStoryPoints);
        }

        // Calculate statistics
        int totalSprints = closedSprints.size();
        
        // Average velocities
        double averageVelocity = velocities.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
        
        double averageVelocityInStoryPoints = velocitiesInStoryPoints.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);

        // Min velocities
        int minVelocity = velocities.stream()
                .mapToInt(Integer::intValue)
                .min()
                .orElse(0);
        
        int minVelocityInStoryPoints = velocitiesInStoryPoints.stream()
                .mapToInt(Integer::intValue)
                .min()
                .orElse(0);

        // Max velocities
        int maxVelocity = velocities.stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);
        
        double maxVelocityInStoryPoints = velocitiesInStoryPoints.stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        // Standard deviation
        double variance = velocities.stream()
                .mapToDouble(v -> Math.pow(v - averageVelocity, 2))
                .average()
                .orElse(0.0);
        double standardDeviation = Math.sqrt(variance);

        double varianceInStoryPoints = velocitiesInStoryPoints.stream()
                .mapToDouble(v -> Math.pow(v - averageVelocityInStoryPoints, 2))
                .average()
                .orElse(0.0);
        double standardDeviationInStoryPoints = Math.sqrt(varianceInStoryPoints);

        // Get last sprint metrics (most recent closed sprint)
        int lastSprintVelocity = 0;
        double lastSprintVelocityInStoryPoints = 0.0;
        
        if (!closedSprints.isEmpty()) {
            // Sort by end date descending to get the most recent
            List<SprintBacklog> sortedSprints = closedSprints.stream()
                    .sorted((s1, s2) -> s2.getEndDate().compareTo(s1.getEndDate()))
                    .collect(Collectors.toList());
            
            SprintBacklog lastSprint = sortedSprints.get(0);
            List<UserStory> lastSprintUserStories = lastSprint.getUserStories();
            
            for (UserStory userStory : lastSprintUserStories) {
                if ("DONE".equals(userStory.getStatus())) {
                    lastSprintVelocity++;
                    lastSprintVelocityInStoryPoints += userStory.getPriority();
                }
            }
        }

        return new VelocityMetrics(
                projectId,
                totalSprints,
                averageVelocity,
                minVelocity,
                maxVelocity,
                minVelocityInStoryPoints,
                maxVelocityInStoryPoints,
                averageVelocityInStoryPoints,
                standardDeviation,
                standardDeviationInStoryPoints,
                lastSprintVelocity,
                lastSprintVelocityInStoryPoints
        );
    }

    public static record VelocityMetrics(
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
}
