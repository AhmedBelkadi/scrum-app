package com.scrum.srumapp.userstory.domain;

import com.scrum.srumapp.userstory.domain.model.UserStory;

import java.util.List;
import java.util.Optional;

public interface UserStoryRepositoryPort {
    UserStory save(UserStory story);
    
    Optional<UserStory> findById(Long id);
    
    List<UserStory> findAll();
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
    
    Optional<Long> findProductBacklogIdByUserStoryId(Long userStoryId);
}
