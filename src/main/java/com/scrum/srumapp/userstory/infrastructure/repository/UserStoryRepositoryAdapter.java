package com.scrum.srumapp.userstory.infrastructure.repository;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.infrastructure.entity.ProductBacklogEntity;
import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.infrastructure.entity.SprintBacklogEntity;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import com.scrum.srumapp.userstory.infrastructure.entity.UserStoryEntity;
import com.scrum.srumapp.userstory.infrastructure.mapper.UserStoryMapper;
import com.scrum.srumapp.epic.infrastructure.entity.EpicEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserStoryRepositoryAdapter implements UserStoryRepositoryPort {
    private final UserStorySpringDataRepository userStorySpringDataRepository;
    private final UserStoryMapper mapper;
    private final EpicRepositoryPort epicRepositoryPort;
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;
    private final ProductBacklogRepositoryPort productBacklogRepositoryPort;
    private final EntityManager entityManager;

    public UserStoryRepositoryAdapter(
            UserStorySpringDataRepository userStorySpringDataRepository,
            UserStoryMapper mapper,
            EpicRepositoryPort epicRepositoryPort,
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort,
            ProductBacklogRepositoryPort productBacklogRepositoryPort,
            EntityManager entityManager
    ) {
        this.userStorySpringDataRepository = userStorySpringDataRepository;
        this.mapper = mapper;
        this.epicRepositoryPort = epicRepositoryPort;
        this.sprintBacklogRepositoryPort = sprintBacklogRepositoryPort;
        this.productBacklogRepositoryPort = productBacklogRepositoryPort;
        this.entityManager = entityManager;
    }

    @Override
    public UserStory save(UserStory story) {
        UserStoryEntity entity = mapper.toEntity(story);
        
        // Set ProductBacklog relationship using entity reference
        if (story.getProductBacklog() != null && story.getProductBacklog().getId() != null) {
            ProductBacklogEntity productBacklogEntity = entityManager.getReference(
                    ProductBacklogEntity.class, story.getProductBacklog().getId());
            entity.setProductBacklog(productBacklogEntity);
        } else if (story.getProductBacklog() == null && story.getId() != null) {
            // Preserve existing relationship if not provided
            userStorySpringDataRepository.findById(story.getId())
                    .ifPresent(existing -> entity.setProductBacklog(existing.getProductBacklog()));
        } else {
            entity.setProductBacklog(null);
        }
        
        // Set Epic relationship using entity reference
        if (story.getEpic() != null && story.getEpic().getId() != null) {
            EpicEntity epicEntity = entityManager.getReference(
                    EpicEntity.class, story.getEpic().getId());
            entity.setEpic(epicEntity);
        } else if (story.getEpic() == null && story.getId() != null) {
            // Preserve existing relationship if not provided
            userStorySpringDataRepository.findById(story.getId())
                    .ifPresent(existing -> entity.setEpic(existing.getEpic()));
        } else {
            entity.setEpic(null);
        }
        
        // Set SprintBacklog relationship using entity reference
        if (story.getSprintBacklog() != null && story.getSprintBacklog().getId() != null) {
            SprintBacklogEntity sprintBacklogEntity = entityManager.getReference(
                    SprintBacklogEntity.class, story.getSprintBacklog().getId());
            entity.setSprintBacklog(sprintBacklogEntity);
        } else if (story.getSprintBacklog() == null && story.getId() != null) {
            // Preserve existing relationship if not provided
            userStorySpringDataRepository.findById(story.getId())
                    .ifPresent(existing -> entity.setSprintBacklog(existing.getSprintBacklog()));
        } else {
            entity.setSprintBacklog(null);
        }
        
        UserStoryEntity saved = userStorySpringDataRepository.save(entity);
        return mapToDomain(saved);
    }

    @Override
    public Optional<UserStory> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        
        return userStorySpringDataRepository.findById(id)
                .map(this::mapToDomain);
    }
    
    private UserStory mapToDomain(UserStoryEntity entity) {
        UserStory domain = mapper.toDomain(entity);
        
        // Load Epic if relationship exists
        if (entity.getEpic() != null) {
            epicRepositoryPort.findById(entity.getEpic().getId())
                    .ifPresent(domain::setEpic);
        }
        
        // Load ProductBacklog if relationship exists
        if (entity.getProductBacklog() != null) {
            productBacklogRepositoryPort.findById(entity.getProductBacklog().getId())
                    .ifPresent(domain::setProductBacklog);
        }
        
        // Load SprintBacklog if relationship exists
        if (entity.getSprintBacklog() != null) {
            sprintBacklogRepositoryPort.findById(entity.getSprintBacklog().getId())
                    .ifPresent(domain::setSprintBacklog);
        }
        
        return domain;
    }

    @Override
    public List<UserStory> findAll() {
        return userStorySpringDataRepository.findAll().stream()
                .map(this::mapToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        userStorySpringDataRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return userStorySpringDataRepository.existsById(id);
    }

    @Override
    public Optional<Long> findProductBacklogIdByUserStoryId(Long userStoryId) {
        return userStorySpringDataRepository.findById(userStoryId)
                .map(entity -> entity.getProductBacklog() != null ? entity.getProductBacklog().getId() : null)
                .filter(id -> id != null);
    }
}
