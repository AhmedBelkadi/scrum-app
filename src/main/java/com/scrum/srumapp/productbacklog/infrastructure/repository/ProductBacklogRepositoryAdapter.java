package com.scrum.srumapp.productbacklog.infrastructure.repository;

import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.productbacklog.infrastructure.entity.ProductBacklogEntity;
import com.scrum.srumapp.productbacklog.infrastructure.mapper.ProductBacklogMapper;
import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.infrastructure.entity.ProjectEntity;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProductBacklogRepositoryAdapter implements ProductBacklogRepositoryPort {
    private final ProductBacklogSpringDataRepository productBacklogSpringDataRepository;
    private final ProductBacklogMapper mapper;
    private final ProjectRepositoryPort projectRepositoryPort;
    private final UserStoryRepositoryPort userStoryRepositoryPort;
    private final EntityManager entityManager;

    public ProductBacklogRepositoryAdapter(
            ProductBacklogSpringDataRepository productBacklogSpringDataRepository,
            ProductBacklogMapper mapper,
            ProjectRepositoryPort projectRepositoryPort,
            UserStoryRepositoryPort userStoryRepositoryPort,
            EntityManager entityManager
    ) {
        this.productBacklogSpringDataRepository = productBacklogSpringDataRepository;
        this.mapper = mapper;
        this.projectRepositoryPort = projectRepositoryPort;
        this.userStoryRepositoryPort = userStoryRepositoryPort;
        this.entityManager = entityManager;
    }

    @Override
    public ProductBacklog save(ProductBacklog productBacklog) {
        ProductBacklogEntity entity = mapper.toEntity(productBacklog);
        // Set Project relationship using entity reference
        if (productBacklog.getProject() != null && productBacklog.getProject().getId() != null) {
            ProjectEntity projectEntity = entityManager.getReference(
                    ProjectEntity.class, productBacklog.getProject().getId());
            entity.setProject(projectEntity);
        } else if (productBacklog.getProject() == null && productBacklog.getId() != null) {
            // Preserve existing relationship if not provided
            productBacklogSpringDataRepository.findById(productBacklog.getId())
                    .ifPresent(existing -> entity.setProject(existing.getProject()));
        } else {
            entity.setProject(null);
        }
        ProductBacklogEntity saved = productBacklogSpringDataRepository.save(entity);
        return mapToDomain(saved);
    }
    
    private ProductBacklog mapToDomain(ProductBacklogEntity entity) {
        ProductBacklog domain = mapper.toDomain(entity);
        // Load Project if relationship exists
        if (entity.getProject() != null) {
            projectRepositoryPort.findById(entity.getProject().getId())
                    .ifPresent(domain::setProject);
        }
        return domain;
    }

    @Override
    public Optional<ProductBacklog> findById(Long id) {
        return productBacklogSpringDataRepository.findById(id)
                .map(this::mapToDomain);
    }

    @Override
    public List<ProductBacklog> findAll() {
        return productBacklogSpringDataRepository.findAll().stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductBacklog> findByProjectId(Long projectId) {
        return productBacklogSpringDataRepository.findByProject_Id(projectId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Long> findProjectIdByUserStoryId(Long userStoryId) {
        // Use the new product_backlog_id column in UserStoryEntity for efficient querying
        return userStoryRepositoryPort.findProductBacklogIdByUserStoryId(userStoryId)
                .flatMap(productBacklogId -> {
                    // Get projectId directly from ProductBacklogEntity without loading full domain object
                    return productBacklogSpringDataRepository.findById(productBacklogId)
                            .map(entity -> entity.getProject() != null ? entity.getProject().getId() : null)
                            .filter(id -> id != null);
                });
    }

    @Override
    public void deleteById(Long id) {
        productBacklogSpringDataRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return productBacklogSpringDataRepository.existsById(id);
    }
}
