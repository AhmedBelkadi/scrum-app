package com.scrum.srumapp.task.infrastructure.repository;

import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.task.infrastructure.entity.TaskEntity;
import com.scrum.srumapp.task.infrastructure.mapper.TaskMapper;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.infrastructure.entity.UserEntity;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.infrastructure.entity.UserStoryEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskRepositoryAdapter implements TaskRepositoryPort {
    private final TaskSpringDataRepository taskSpringDataRepository;
    private final TaskMapper mapper;
    private final UserStoryRepositoryPort userStoryRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final EntityManager entityManager;

    public TaskRepositoryAdapter(
            TaskSpringDataRepository taskSpringDataRepository,
            TaskMapper mapper,
            UserStoryRepositoryPort userStoryRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            EntityManager entityManager
    ) {
        this.taskSpringDataRepository = taskSpringDataRepository;
        this.mapper = mapper;
        this.userStoryRepositoryPort = userStoryRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.entityManager = entityManager;
    }

    @Override
    public Task save(Task task) {
        TaskEntity entity = mapper.toEntity(task);
        
        // Set UserStory relationship using entity reference
        if (task.getUserStory() != null && task.getUserStory().getId() != null) {
            UserStoryEntity userStoryEntity = entityManager.getReference(
                    UserStoryEntity.class, task.getUserStory().getId());
            entity.setUserStory(userStoryEntity);
        } else if (task.getUserStory() == null && task.getId() != null) {
            // Preserve existing relationship if not provided
            taskSpringDataRepository.findById(task.getId())
                    .ifPresent(existing -> entity.setUserStory(existing.getUserStory()));
        }
        
        // Set assignedTo User relationship using entity reference
        if (task.getAssignedTo() != null && task.getAssignedTo().getId() != null) {
            UserEntity userEntity = entityManager.getReference(
                    UserEntity.class, task.getAssignedTo().getId());
            entity.setAssignedTo(userEntity);
        } else if (task.getAssignedTo() == null && task.getId() != null) {
            // Preserve existing relationship if not provided
            taskSpringDataRepository.findById(task.getId())
                    .ifPresent(existing -> entity.setAssignedTo(existing.getAssignedTo()));
        } else {
            entity.setAssignedTo(null);
        }
        
        TaskEntity saved = taskSpringDataRepository.save(entity);
        
        // Don't use mapToDomain for newly created tasks - return the original task with updated ID
        // mapToDomain would call the constructor again and lose the UserStory reference
        if (task.getId() == null) {
            // New task - set the ID from saved entity
            task.setId(saved.getId());
            return task;
        } else {
            // Existing task - use mapToDomain to reload from database
            return mapToDomain(saved);
        }
    }

    @Override
    public Optional<Task> findById(Long id) {
        return taskSpringDataRepository.findById(id)
                .map(this::mapToDomain);
    }

    @Override
    public List<Task> findAll() {
        return taskSpringDataRepository.findAll().stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findByUserStoryId(Long userStoryId) {
        return taskSpringDataRepository.findByUserStory_Id(userStoryId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        taskSpringDataRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return taskSpringDataRepository.existsById(id);
    }

    private Task mapToDomain(TaskEntity entity) {
        Task task = mapper.toDomain(entity);
        
        // Map UserStory relation
        if (entity.getUserStory() != null) {
            userStoryRepositoryPort.findById(entity.getUserStory().getId())
                    .ifPresent(task::setUserStory);
        }
        
        // Map assignedTo User relation
        if (entity.getAssignedTo() != null) {
            userRepositoryPort.findById(entity.getAssignedTo().getId())
                    .ifPresent(task::setAssignedTo);
        }
        
        return task;
    }
}
