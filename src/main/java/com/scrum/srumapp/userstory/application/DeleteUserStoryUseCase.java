package com.scrum.srumapp.userstory.application;

import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class DeleteUserStoryUseCase {
    private final UserStoryRepositoryPort repo;
    
    public DeleteUserStoryUseCase(UserStoryRepositoryPort repo) {
        this.repo = repo;
    }

    @Transactional
    public void execute(Long id) {
        if (!repo.existsById(id)) {
            throw new NoSuchElementException("UserStory not found with id: " + id);
        }
        repo.deleteById(id);
    }
}
