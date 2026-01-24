package com.scrum.srumapp.productbacklog.application;

import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;

import java.util.List;
import java.util.NoSuchElementException;

public class GetProductBacklogUseCase {
    private final ProductBacklogRepositoryPort repository;

    public GetProductBacklogUseCase(ProductBacklogRepositoryPort repository) {
        this.repository = repository;
    }

    public ProductBacklog getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("ProductBacklog not found with id: " + id));
    }

    public List<ProductBacklog> getAll() {
        return repository.findAll();
    }

    public List<ProductBacklog> getByProjectId(Long projectId) {
        return repository.findByProjectId(projectId);
    }
}
