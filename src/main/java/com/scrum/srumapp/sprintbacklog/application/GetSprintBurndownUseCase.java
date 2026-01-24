package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.task.domain.model.TaskStatus;
import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;

public class GetSprintBurndownUseCase {
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;
    private final TaskRepositoryPort taskRepositoryPort;

    public GetSprintBurndownUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort,
            TaskRepositoryPort taskRepositoryPort
    ) {
        this.sprintBacklogRepositoryPort = sprintBacklogRepositoryPort;
        this.taskRepositoryPort = taskRepositoryPort;
    }

    public BurndownReport execute(Long sprintId) {
        SprintBacklog sprintBacklog = sprintBacklogRepositoryPort.findById(sprintId)
                .orElseThrow(() -> new NoSuchElementException("SprintBacklog not found with id: " + sprintId));

        // Get all tasks from all user stories in the sprint
        List<UserStory> userStories = sprintBacklog.getUserStories();
        int totalTasks = 0;
        int remainingTasks = 0;
        int completedTasks = 0;
        int inProgressTasks = 0;
        int toDoTasks = 0;

        for (UserStory userStory : userStories) {
            List<Task> tasks = taskRepositoryPort.findByUserStoryId(userStory.getId());
            totalTasks += tasks.size();

            for (Task task : tasks) {
                TaskStatus status = task.getStatus();
                if (status == TaskStatus.DONE) {
                    completedTasks++;
                } else if (status == TaskStatus.IN_PROGRESS) {
                    inProgressTasks++;
                    remainingTasks++;
                } else if (status == TaskStatus.TO_DO) {
                    toDoTasks++;
                    remainingTasks++;
                }
            }
        }

        // Calculate days
        Date startDate = sprintBacklog.getStartDate();
        Date endDate = sprintBacklog.getEndDate();
        Date currentDate = new Date();

        int totalDays = calculateDaysBetween(startDate, endDate);
        int daysElapsed = calculateDaysBetween(startDate, currentDate);
        int daysRemaining = totalDays - daysElapsed;

        // Ensure days don't go negative
        if (daysElapsed > totalDays) {
            daysElapsed = totalDays;
        }
        if (daysRemaining < 0) {
            daysRemaining = 0;
        }

        // Calculate ideal burndown rate
        double idealTasksPerDay = totalDays > 0 ? (double) totalTasks / totalDays : 0;
        double idealRemaining = totalDays > 0 && daysElapsed >= 0 
                ? totalTasks - (idealTasksPerDay * daysElapsed) 
                : totalTasks;
        
        // Ensure ideal remaining doesn't go negative
        if (idealRemaining < 0) {
            idealRemaining = 0;
        }

        // Calculate completion percentage
        double completionPercentage = totalTasks > 0 
                ? (double) completedTasks / totalTasks * 100 
                : 0;
        double idealCompletionPercentage = totalDays > 0 && daysElapsed >= 0
                ? (double) daysElapsed / totalDays * 100
                : 0;

        return new BurndownReport(
                sprintBacklog.getId(),
                sprintBacklog.getName(),
                sprintBacklog.getStatus(),
                sprintBacklog.getStartDate(),
                sprintBacklog.getEndDate(),
                currentDate,
                totalTasks,
                remainingTasks,
                completedTasks,
                inProgressTasks,
                toDoTasks,
                totalDays,
                daysElapsed,
                daysRemaining,
                Math.max(0, (int) Math.round(idealRemaining)),
                completionPercentage,
                idealCompletionPercentage
        );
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

    public static record BurndownReport(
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
}
