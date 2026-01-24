package com.scrum.srumapp.userstoryhistory.infrastructure.repository;

import com.scrum.srumapp.userstoryhistory.infrastructure.entity.UserStoryHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStoryHistorySpringDataRepository extends JpaRepository<UserStoryHistoryEntity, Long> {
    List<UserStoryHistoryEntity> findByUserStory_IdOrderByChangedAtDesc(Long userStoryId);
}
