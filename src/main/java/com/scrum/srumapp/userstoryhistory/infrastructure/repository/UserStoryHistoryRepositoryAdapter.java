package com.scrum.srumapp.userstoryhistory.infrastructure.repository;

import com.scrum.srumapp.userstoryhistory.domain.UserStoryHistoryRepositoryPort;
import com.scrum.srumapp.userstoryhistory.domain.model.UserStoryHistory;
import com.scrum.srumapp.userstoryhistory.infrastructure.entity.UserStoryHistoryEntity;
import com.scrum.srumapp.userstoryhistory.infrastructure.mapper.UserStoryHistoryMapper;
import com.scrum.srumapp.userstory.infrastructure.entity.UserStoryEntity;
import com.scrum.srumapp.user.infrastructure.entity.UserEntity;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.stream.Collectors;

public class UserStoryHistoryRepositoryAdapter implements UserStoryHistoryRepositoryPort {
    private final UserStoryHistorySpringDataRepository springDataRepository;
    private final UserStoryHistoryMapper mapper;
    private final EntityManager entityManager;

    public UserStoryHistoryRepositoryAdapter(
            UserStoryHistorySpringDataRepository springDataRepository,
            UserStoryHistoryMapper mapper,
            EntityManager entityManager
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public UserStoryHistory save(UserStoryHistory userStoryHistory) {
        UserStoryHistoryEntity entity = mapper.toEntity(userStoryHistory);
        
        // Set UserStory relationship using entity reference
        if (userStoryHistory.getUserStoryId() != null) {
            UserStoryEntity userStoryEntity = entityManager.getReference(
                    UserStoryEntity.class, userStoryHistory.getUserStoryId());
            entity.setUserStory(userStoryEntity);
        }
        
        // Set changedByUser relationship using entity reference
        if (userStoryHistory.getChangedByUserId() != null) {
            UserEntity userEntity = entityManager.getReference(
                    UserEntity.class, userStoryHistory.getChangedByUserId());
            entity.setChangedByUser(userEntity);
        }
        
        UserStoryHistoryEntity saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<UserStoryHistory> findByUserStoryId(Long userStoryId) {
        return springDataRepository.findByUserStory_IdOrderByChangedAtDesc(userStoryId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }
}
