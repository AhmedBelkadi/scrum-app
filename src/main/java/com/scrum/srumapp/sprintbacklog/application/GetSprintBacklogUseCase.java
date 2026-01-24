package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;

import java.util.List;
import java.util.NoSuchElementException;

public class GetSprintBacklogUseCase {
    private final SprintBacklogRepositoryPort repository;

    public GetSprintBacklogUseCase(SprintBacklogRepositoryPort repository) {
        this.repository = repository;
    }

    public SprintBacklog getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("SprintBacklog not found with id: " + id));
    }

    public List<SprintBacklog> getAll() {
        return repository.findAll();
    }

    public List<SprintBacklog> getByProjectId(Long projectId) {
        return repository.findByProjectId(projectId);
    }
}
