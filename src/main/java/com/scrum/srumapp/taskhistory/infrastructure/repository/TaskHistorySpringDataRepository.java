package com.scrum.srumapp.taskhistory.infrastructure.repository;

import com.scrum.srumapp.taskhistory.infrastructure.entity.TaskHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskHistorySpringDataRepository extends JpaRepository<TaskHistoryEntity, Long> {
    List<TaskHistoryEntity> findByTask_IdOrderByChangedAtDesc(Long taskId);
}
