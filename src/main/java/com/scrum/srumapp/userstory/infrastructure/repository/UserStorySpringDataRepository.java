package com.scrum.srumapp.userstory.infrastructure.repository;

import com.scrum.srumapp.userstory.infrastructure.entity.UserStoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserStorySpringDataRepository extends JpaRepository<UserStoryEntity, Long> {
    @Query("SELECT u.productBacklog.id FROM UserStoryEntity u WHERE u.id = :userStoryId")
    Optional<Long> findProductBacklogIdByUserStoryId(@Param("userStoryId") Long userStoryId);
}
