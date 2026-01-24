package com.scrum.srumapp.task.domain;

import com.scrum.srumapp.task.domain.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepositoryPort {
    Task save(Task task);
    
    Optional<Task> findById(Long id);
    
    List<Task> findAll();
    
    List<Task> findByUserStoryId(Long userStoryId);
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
}
