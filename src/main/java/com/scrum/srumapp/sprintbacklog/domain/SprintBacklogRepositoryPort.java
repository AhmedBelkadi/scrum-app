package com.scrum.srumapp.sprintbacklog.domain;

import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;

import java.util.List;
import java.util.Optional;

public interface SprintBacklogRepositoryPort {
    SprintBacklog save(SprintBacklog sprintBacklog);
    
    Optional<SprintBacklog> findById(Long id);
    
    List<SprintBacklog> findAll();
    
    List<SprintBacklog> findByProjectId(Long projectId);
    
    List<SprintBacklog> findByStatus(String status);
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
}
