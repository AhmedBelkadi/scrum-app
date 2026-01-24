package com.scrum.srumapp.task.application;

import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.taskhistory.domain.service.TaskHistoryService;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class AssignTaskToDeveloperUseCase {
    private final TaskRepositoryPort taskRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final TaskHistoryService taskHistoryService;

    public AssignTaskToDeveloperUseCase(
            TaskRepositoryPort taskRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            TaskHistoryService taskHistoryService
    ) {
        this.taskRepositoryPort = taskRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.taskHistoryService = taskHistoryService;
    }

    @Transactional
    public Task execute(Input input) {
        Task task = taskRepositoryPort.findById(input.taskId)
                .orElseThrow(() -> new NoSuchElementException("Task not found with id: " + input.taskId));

        User user = userRepositoryPort.findById(input.userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + input.userId));

        Long oldAssignedToId = task.getAssignedTo() != null ? task.getAssignedTo().getId() : null;
        task.assignTo(user);
        Task saved = taskRepositoryPort.save(task);
        
        // Record history
        taskHistoryService.recordHistory(
                saved.getId(),
                "ASSIGN",
                "assignedTo",
                oldAssignedToId != null ? oldAssignedToId.toString() : null,
                saved.getAssignedTo() != null ? saved.getAssignedTo().getId().toString() : null
        );
        
        return saved;
    }

    public static record Input(
            Long taskId,
            Long userId
    ) {}
}
