package com.scrum.srumapp.sprintbacklog.infrastructure.repository;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.infrastructure.entity.ProjectEntity;
import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.sprintbacklog.infrastructure.entity.SprintBacklogEntity;
import com.scrum.srumapp.sprintbacklog.infrastructure.mapper.SprintBacklogMapper;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SprintBacklogRepositoryAdapter implements SprintBacklogRepositoryPort {
    private final SprintBacklogSpringDataRepository sprintBacklogSpringDataRepository;
    private final SprintBacklogMapper mapper;
    private final ProjectRepositoryPort projectRepositoryPort;
    private final EntityManager entityManager;

    public SprintBacklogRepositoryAdapter(
            SprintBacklogSpringDataRepository sprintBacklogSpringDataRepository,
            SprintBacklogMapper mapper,
            ProjectRepositoryPort projectRepositoryPort,
            EntityManager entityManager
    ) {
        this.sprintBacklogSpringDataRepository = sprintBacklogSpringDataRepository;
        this.mapper = mapper;
        this.projectRepositoryPort = projectRepositoryPort;
        this.entityManager = entityManager;
    }

    @Override
    public SprintBacklog save(SprintBacklog sprintBacklog) {
        SprintBacklogEntity entity = mapper.toEntity(sprintBacklog);
        // Set Project relationship using entity reference
        if (sprintBacklog.getProject() != null && sprintBacklog.getProject().getId() != null) {
            ProjectEntity projectEntity = entityManager.getReference(
                    ProjectEntity.class, sprintBacklog.getProject().getId());
            entity.setProject(projectEntity);
        } else if (sprintBacklog.getProject() == null && sprintBacklog.getId() != null) {
            // Preserve existing relationship if not provided
            sprintBacklogSpringDataRepository.findById(sprintBacklog.getId())
                    .ifPresent(existing -> entity.setProject(existing.getProject()));
        } else {
            entity.setProject(null);
        }
        SprintBacklogEntity saved = sprintBacklogSpringDataRepository.save(entity);
        return mapToDomain(saved);
    }
    
    private SprintBacklog mapToDomain(SprintBacklogEntity entity) {
        SprintBacklog domain = mapper.toDomain(entity);
        // Load Project if relationship exists
        if (entity.getProject() != null) {
            projectRepositoryPort.findById(entity.getProject().getId())
                    .ifPresent(domain::setProject);
        }
        return domain;
    }

    @Override
    public Optional<SprintBacklog> findById(Long id) {
        return sprintBacklogSpringDataRepository.findById(id)
                .map(this::mapToDomain);
    }

    @Override
    public List<SprintBacklog> findAll() {
        return sprintBacklogSpringDataRepository.findAll().stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<SprintBacklog> findByProjectId(Long projectId) {
        return sprintBacklogSpringDataRepository.findByProject_Id(projectId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<SprintBacklog> findByStatus(String status) {
        return sprintBacklogSpringDataRepository.findByStatus(status).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        sprintBacklogSpringDataRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return sprintBacklogSpringDataRepository.existsById(id);
    }
}
