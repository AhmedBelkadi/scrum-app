package com.scrum.srumapp.task.application;

import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.task.domain.model.Task;

import java.util.List;
import java.util.NoSuchElementException;

public class GetTaskUseCase {
    private final TaskRepositoryPort repository;

    public GetTaskUseCase(TaskRepositoryPort repository) {
        this.repository = repository;
    }

    public Task getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task not found with id: " + id));
    }

    public List<Task> getAll() {
        return repository.findAll();
    }

    public List<Task> getByUserStoryId(Long userStoryId) {
        return repository.findByUserStoryId(userStoryId);
    }
}
