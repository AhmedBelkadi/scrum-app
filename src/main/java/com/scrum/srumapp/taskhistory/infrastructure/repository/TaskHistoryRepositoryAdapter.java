package com.scrum.srumapp.taskhistory.infrastructure.repository;

import com.scrum.srumapp.taskhistory.domain.TaskHistoryRepositoryPort;
import com.scrum.srumapp.taskhistory.domain.model.TaskHistory;
import com.scrum.srumapp.taskhistory.infrastructure.entity.TaskHistoryEntity;
import com.scrum.srumapp.taskhistory.infrastructure.mapper.TaskHistoryMapper;
import com.scrum.srumapp.task.infrastructure.entity.TaskEntity;
import com.scrum.srumapp.user.infrastructure.entity.UserEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.stream.Collectors;

public class TaskHistoryRepositoryAdapter implements TaskHistoryRepositoryPort {
    private final TaskHistorySpringDataRepository springDataRepository;
    private final TaskHistoryMapper mapper;
    private final EntityManager entityManager;

    public TaskHistoryRepositoryAdapter(
            TaskHistorySpringDataRepository springDataRepository,
            TaskHistoryMapper mapper,
            EntityManager entityManager
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public TaskHistory save(TaskHistory taskHistory) {
        TaskHistoryEntity entity = mapper.toEntity(taskHistory);
        
        // Set Task relationship using entity reference
        if (taskHistory.getTaskId() != null) {
            TaskEntity taskEntity = entityManager.getReference(
                    TaskEntity.class, taskHistory.getTaskId());
            entity.setTask(taskEntity);
        }
        
        // Set changedByUser relationship using entity reference
        if (taskHistory.getChangedByUserId() != null) {
            UserEntity userEntity = entityManager.getReference(
                    UserEntity.class, taskHistory.getChangedByUserId());
            entity.setChangedByUser(userEntity);
        }
        
        TaskHistoryEntity saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<TaskHistory> findByTaskId(Long taskId) {
        return springDataRepository.findByTask_IdOrderByChangedAtDesc(taskId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
