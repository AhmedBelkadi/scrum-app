package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class GetSprintHistoryUseCase {
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;
    private final TaskRepositoryPort taskRepositoryPort;

    public GetSprintHistoryUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort,
            TaskRepositoryPort taskRepositoryPort
    ) {
        this.sprintBacklogRepositoryPort = sprintBacklogRepositoryPort;
        this.taskRepositoryPort = taskRepositoryPort;
    }

    public List<SprintHistoryItem> execute(Long projectId) {
        // Get all closed sprints, optionally filtered by project
        List<SprintBacklog> allClosedSprints = sprintBacklogRepositoryPort.findByStatus("CLOSED");
        
        List<SprintBacklog> closedSprints = projectId != null
                ? allClosedSprints.stream()
                    .filter(sprint -> sprint.getProject() != null && sprint.getProject().getId().equals(projectId))
                    .collect(Collectors.toList())
                : allClosedSprints;

        List<SprintHistoryItem> history = new ArrayList<>();

        for (SprintBacklog sprint : closedSprints) {
            List<UserStory> userStories = sprint.getUserStories();
            
            // Calculate metrics
            int totalUserStories = userStories.size();
            int completedUserStories = 0;
            int totalStoryPoints = 0;
            int completedStoryPoints = 0;
            int totalTasks = 0;
            int completedTasks = 0;

            for (UserStory userStory : userStories) {
                totalStoryPoints += userStory.getPriority();
                
                if ("DONE".equals(userStory.getStatus())) {
                    completedUserStories++;
                    completedStoryPoints += userStory.getPriority();
                }

                // Count tasks
                var tasks = taskRepositoryPort.findByUserStoryId(userStory.getId());
                totalTasks += tasks.size();
                completedTasks += (int) tasks.stream()
                        .filter(task -> task.getStatus().toString().equals("DONE"))
                        .count();
            }

            // Calculate velocity (number of completed user stories or story points)
            int velocity = completedUserStories; // Velocity in user stories
            int velocityInStoryPoints = completedStoryPoints; // Velocity in story points

            // Calculate sprint duration
            int duration = calculateDaysBetween(sprint.getStartDate(), sprint.getEndDate());

            history.add(new SprintHistoryItem(
                    sprint.getId(),
                    sprint.getName(),
                    sprint.getStartDate(),
                    sprint.getEndDate(),
                    duration,
                    totalUserStories,
                    completedUserStories,
                    totalStoryPoints,
                    completedStoryPoints,
                    totalTasks,
                    completedTasks,
                    velocity,
                    velocityInStoryPoints,
                    sprint.getProject() != null ? sprint.getProject().getId() : null
            ));
        }

        // Sort by end date descending (most recent first)
        history.sort((a, b) -> b.endDate().compareTo(a.endDate()));

        return history;
    }

    private int calculateDaysBetween(Date start, Date end) {
        if (start == null || end == null) {
            return 0;
        }
        
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(start);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);

        Calendar endCal = Calendar.getInstance();
        endCal.setTime(end);
        endCal.set(Calendar.HOUR_OF_DAY, 0);
        endCal.set(Calendar.MINUTE, 0);
        endCal.set(Calendar.SECOND, 0);
        endCal.set(Calendar.MILLISECOND, 0);

        long diffInMillis = endCal.getTimeInMillis() - startCal.getTimeInMillis();
        return (int) (diffInMillis / (1000 * 60 * 60 * 24));
    }

    public static record SprintHistoryItem(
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
}
