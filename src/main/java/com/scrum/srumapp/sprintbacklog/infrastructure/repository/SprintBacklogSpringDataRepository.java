package com.scrum.srumapp.sprintbacklog.infrastructure.repository;

import com.scrum.srumapp.sprintbacklog.infrastructure.entity.SprintBacklogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SprintBacklogSpringDataRepository extends JpaRepository<SprintBacklogEntity, Long> {
    List<SprintBacklogEntity> findByProject_Id(Long projectId);
    List<SprintBacklogEntity> findByStatus(String status);
}
