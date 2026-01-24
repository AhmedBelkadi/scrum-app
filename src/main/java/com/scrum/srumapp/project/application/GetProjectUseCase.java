package com.scrum.srumapp.project.application;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;

import java.util.List;
import java.util.NoSuchElementException;

public class GetProjectUseCase {
    private final ProjectRepositoryPort repo;

    public GetProjectUseCase(ProjectRepositoryPort repo) {
        this.repo = repo;
    }

    public Project getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + id));
    }

    public List<Project> getAll() {
        return repo.findAll();
    }
}
