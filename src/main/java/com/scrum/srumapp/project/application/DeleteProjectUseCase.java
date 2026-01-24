package com.scrum.srumapp.project.application;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class DeleteProjectUseCase {
    private final ProjectRepositoryPort repo;

    public DeleteProjectUseCase(ProjectRepositoryPort repo) {
        this.repo = repo;
    }

    @Transactional
    public void execute(Long id) {
        if (!repo.existsById(id)) {
            throw new NoSuchElementException("Project not found with id: " + id);
        }
        repo.deleteById(id);
    }
}
