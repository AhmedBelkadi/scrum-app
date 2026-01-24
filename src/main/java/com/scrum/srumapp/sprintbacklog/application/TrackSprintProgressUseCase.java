package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class TrackSprintProgressUseCase {
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;

    public TrackSprintProgressUseCase(SprintBacklogRepositoryPort sprintBacklogRepositoryPort) {
        this.sprintBacklogRepositoryPort = sprintBacklogRepositoryPort;
    }

    public ProgressReport execute(Long sprintId) {
        SprintBacklog sprintBacklog = sprintBacklogRepositoryPort.findById(sprintId)
                .orElseThrow(() -> new NoSuchElementException("SprintBacklog not found with id: " + sprintId));

        int totalUserStories = sprintBacklog.getUserStories().size();
        int doneUserStories = 0;
        int inProgressUserStories = 0;
        int toDoUserStories = 0;

        Map<String, Integer> taskStatusCount = new HashMap<>();
        taskStatusCount.put("TO_DO", 0);
        taskStatusCount.put("IN_PROGRESS", 0);
        taskStatusCount.put("DONE", 0);

        for (UserStory userStory : sprintBacklog.getUserStories()) {
            String status = userStory.getStatus();
            if ("DONE".equals(status)) {
                doneUserStories++;
            } else if ("IN_PROGRESS".equals(status)) {
                inProgressUserStories++;
            } else {
                toDoUserStories++;
            }
        }

        return new ProgressReport(
                sprintBacklog.getId(),
                sprintBacklog.getName(),
                sprintBacklog.getStatus(),
                totalUserStories,
                doneUserStories,
                inProgressUserStories,
                toDoUserStories,
                taskStatusCount
        );
    }

    public static record ProgressReport(
            Long sprintId,
            String sprintName,
            String status,
            int totalUserStories,
            int doneUserStories,
            int inProgressUserStories,
            int toDoUserStories,
            Map<String, Integer> taskStatusCount
    ) {}
}
