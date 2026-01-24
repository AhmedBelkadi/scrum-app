package com.scrum.srumapp.taskhistory.domain.service;

import com.scrum.srumapp.shared.domain.service.CurrentUserService;
import com.scrum.srumapp.taskhistory.domain.TaskHistoryRepositoryPort;
import com.scrum.srumapp.taskhistory.domain.model.TaskHistory;
import com.scrum.srumapp.user.domain.UserRepositoryPort;

import java.util.Objects;

public class TaskHistoryService {
    private final TaskHistoryRepositoryPort taskHistoryRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public TaskHistoryService(
            TaskHistoryRepositoryPort taskHistoryRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        this.taskHistoryRepositoryPort = Objects.requireNonNull(taskHistoryRepositoryPort);
        this.userRepositoryPort = Objects.requireNonNull(userRepositoryPort);
    }

    public void recordHistory(Long taskId, String action, String fieldName, String oldValue, String newValue) {
        Long changedByUserId = CurrentUserService.getCurrentUserEmail()
                .flatMap(userRepositoryPort::findByEmail)
                .map(user -> user.getId())
                .orElse(null);

        TaskHistory history = new TaskHistory(taskId, action, fieldName, oldValue, newValue, changedByUserId);
        taskHistoryRepositoryPort.save(history);
    }
}
