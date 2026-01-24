package com.scrum.srumapp.project.infrastructure.repository;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.project.infrastructure.entity.ProjectEntity;
import com.scrum.srumapp.project.infrastructure.mapper.ProjectMapper;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProjectRepositoryAdapter implements ProjectRepositoryPort {
    private final ProjectSpringDataRepository springDataRepository;
    private final ProjectMapper mapper;

    public ProjectRepositoryAdapter(
            ProjectSpringDataRepository springDataRepository,
            ProjectMapper mapper
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Project save(Project project) {
        ProjectEntity entity = mapper.toEntity(project);
        ProjectEntity saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Project> findById(Long id) {
        return springDataRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Project> findAll() {
        return springDataRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return springDataRepository.existsById(id);
    }
}
