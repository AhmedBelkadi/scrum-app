package com.scrum.srumapp.taskhistory.domain;

import com.scrum.srumapp.taskhistory.domain.model.TaskHistory;

import java.util.List;

public interface TaskHistoryRepositoryPort {
    TaskHistory save(TaskHistory taskHistory);
    List<TaskHistory> findByTaskId(Long taskId);
}
