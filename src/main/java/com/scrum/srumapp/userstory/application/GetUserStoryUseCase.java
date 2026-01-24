package com.scrum.srumapp.userstory.application;

import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.List;
import java.util.NoSuchElementException;

public class GetUserStoryUseCase {
    private final UserStoryRepositoryPort repository;

    public GetUserStoryUseCase(UserStoryRepositoryPort repository) {
        this.repository = repository;
    }

    public UserStory getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("UserStory not found with id: " + id));
    }

    public List<UserStory> getAll() {
        return repository.findAll();
    }
}
