package com.scrum.srumapp.task.application;

import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.task.domain.model.TaskStatus;
import com.scrum.srumapp.taskhistory.domain.service.TaskHistoryService;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class UpdateTaskStatusUseCase {
    private final TaskRepositoryPort taskRepositoryPort;
    private final TaskHistoryService taskHistoryService;

    public UpdateTaskStatusUseCase(
            TaskRepositoryPort taskRepositoryPort,
            TaskHistoryService taskHistoryService
    ) {
        this.taskRepositoryPort = taskRepositoryPort;
        this.taskHistoryService = taskHistoryService;
    }

    @Transactional
    public Task execute(Input input) {
        Task task = taskRepositoryPort.findById(input.taskId)
                .orElseThrow(() -> new NoSuchElementException("Task not found with id: " + input.taskId));

        TaskStatus oldStatus = task.getStatus();
        
        switch (input.newStatus) {
            case IN_PROGRESS -> task.markAsInProgress();
            case DONE -> task.markAsDone();
            case TO_DO -> {
                if (task.getStatus().equals(TaskStatus.IN_PROGRESS) || task.getStatus().equals(TaskStatus.DONE)) {
                    throw new IllegalStateException("Cannot change task status back to TO_DO once it has progressed");
                }
                task.setStatus(TaskStatus.TO_DO);
            }
        }

        Task saved = taskRepositoryPort.save(task);
        
        // Record history
        if (oldStatus != null && !oldStatus.equals(saved.getStatus())) {
            taskHistoryService.recordHistory(
                    saved.getId(),
                    "UPDATE_STATUS",
                    "status",
                    oldStatus != null ? oldStatus.name() : null,
                    saved.getStatus() != null ? saved.getStatus().name() : null
            );
        }
        
        return saved;
    }

    public static record Input(
            Long taskId,
            TaskStatus newStatus
    ) {}
}
