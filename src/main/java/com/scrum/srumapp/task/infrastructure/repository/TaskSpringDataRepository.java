package com.scrum.srumapp.task.infrastructure.repository;

import com.scrum.srumapp.task.infrastructure.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskSpringDataRepository extends JpaRepository<TaskEntity, Long> {
    List<TaskEntity> findByUserStory_Id(Long userStoryId);
}
