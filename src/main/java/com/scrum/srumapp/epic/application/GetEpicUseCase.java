package com.scrum.srumapp.epic.application;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.epic.domain.model.Epic;

import java.util.List;
import java.util.NoSuchElementException;

public class GetEpicUseCase {
    private final EpicRepositoryPort repository;

    public GetEpicUseCase(EpicRepositoryPort repository) {
        this.repository = repository;
    }

    public Epic getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Epic not found with id: " + id));
    }

    public List<Epic> getAll() {
        return repository.findAll();
    }
}
