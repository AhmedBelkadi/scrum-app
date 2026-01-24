package com.scrum.srumapp.taskhistory.application;

import com.scrum.srumapp.taskhistory.domain.TaskHistoryRepositoryPort;
import com.scrum.srumapp.taskhistory.domain.model.TaskHistory;

import java.util.List;
import java.util.Objects;

public class GetTaskHistoryUseCase {
    private final TaskHistoryRepositoryPort taskHistoryRepositoryPort;

    public GetTaskHistoryUseCase(TaskHistoryRepositoryPort taskHistoryRepositoryPort) {
        this.taskHistoryRepositoryPort = Objects.requireNonNull(taskHistoryRepositoryPort);
    }

    public List<TaskHistory> execute(Long taskId) {
        return taskHistoryRepositoryPort.findByTaskId(taskId);
    }
}
