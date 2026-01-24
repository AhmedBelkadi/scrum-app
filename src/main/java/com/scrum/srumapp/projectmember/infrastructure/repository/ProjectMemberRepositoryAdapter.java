package com.scrum.srumapp.projectmember.infrastructure.repository;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.project.infrastructure.entity.ProjectEntity;
import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.projectmember.domain.model.ProjectMember;
import com.scrum.srumapp.projectmember.infrastructure.entity.ProjectMemberEntity;
import com.scrum.srumapp.projectmember.infrastructure.mapper.ProjectMemberMapper;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.infrastructure.entity.UserEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProjectMemberRepositoryAdapter implements ProjectMemberRepositoryPort {
    private final ProjectMemberSpringDataRepository springDataRepository;
    private final ProjectMemberMapper mapper;
    private final UserRepositoryPort userRepositoryPort;
    private final ProjectRepositoryPort projectRepositoryPort;
    private final EntityManager entityManager;

    public ProjectMemberRepositoryAdapter(
            ProjectMemberSpringDataRepository springDataRepository,
            ProjectMemberMapper mapper,
            UserRepositoryPort userRepositoryPort,
            ProjectRepositoryPort projectRepositoryPort,
            EntityManager entityManager
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
        this.userRepositoryPort = userRepositoryPort;
        this.projectRepositoryPort = projectRepositoryPort;
        this.entityManager = entityManager;
    }

    @Override
    public ProjectMember save(ProjectMember projectMember) {
        ProjectMemberEntity entity = mapper.toEntity(projectMember);
        
        // Set User relationship using entity reference
        if (projectMember.getUser() != null && projectMember.getUser().getId() != null) {
            UserEntity userEntity = entityManager.getReference(
                    UserEntity.class, projectMember.getUser().getId());
            entity.setUser(userEntity);
        }
        
        // Set Project relationship using entity reference
        if (projectMember.getProject() != null && projectMember.getProject().getId() != null) {
            ProjectEntity projectEntity = entityManager.getReference(
                    ProjectEntity.class, projectMember.getProject().getId());
            entity.setProject(projectEntity);
        }
        
        ProjectMemberEntity saved = springDataRepository.save(entity);
        return mapToDomain(saved);
    }

    @Override
    public Optional<ProjectMember> findById(Long id) {
        return springDataRepository.findById(id)
                .map(this::mapToDomain);
    }

    @Override
    public Optional<ProjectMember> findByUserIdAndProjectId(Long userId, Long projectId) {
        return springDataRepository.findByUser_IdAndProject_Id(userId, projectId)
                .map(this::mapToDomain);
    }

    @Override
    public List<ProjectMember> findByUserId(Long userId) {
        return springDataRepository.findByUser_Id(userId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectMember> findByProjectId(Long projectId) {
        return springDataRepository.findByProject_Id(projectId).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectMember> findByProjectIdAndRole(Long projectId, com.scrum.srumapp.user.domain.model.UserRole role) {
        return springDataRepository.findByProject_IdAndRole(projectId, role).stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByUserIdAndProjectId(Long userId, Long projectId) {
        return springDataRepository.existsByUser_IdAndProject_Id(userId, projectId);
    }

    @Override
    public void deleteById(Long id) {
        springDataRepository.deleteById(id);
    }

    @Override
    public void deleteByUserIdAndProjectId(Long userId, Long projectId) {
        springDataRepository.deleteByUser_IdAndProject_Id(userId, projectId);
    }

    private ProjectMember mapToDomain(ProjectMemberEntity entity) {
        ProjectMember domain = mapper.toDomain(entity);
        
        // Set role (ignored in mapper to force no-arg constructor usage)
        if (entity.getRole() != null) {
            domain.setRole(entity.getRole());
        }
        
        // Map User relation
        if (entity.getUser() != null) {
            User user = userRepositoryPort.findById(entity.getUser().getId())
                    .orElseThrow(() -> new NoSuchElementException("User not found with id: " + entity.getUser().getId()));
            domain.setUser(user);
        }
        
        // Map Project relation
        if (entity.getProject() != null) {
            Project project = projectRepositoryPort.findById(entity.getProject().getId())
                    .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + entity.getProject().getId()));
            domain.setProject(project);
        }
        
        return domain;
    }
}
