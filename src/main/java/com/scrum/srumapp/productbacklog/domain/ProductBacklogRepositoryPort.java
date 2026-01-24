package com.scrum.srumapp.productbacklog.domain;

import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;

import java.util.List;
import java.util.Optional;

public interface ProductBacklogRepositoryPort {
    ProductBacklog save(ProductBacklog productBacklog);
    
    Optional<ProductBacklog> findById(Long id);
    
    List<ProductBacklog> findAll();
    
    List<ProductBacklog> findByProjectId(Long projectId);
    
    Optional<Long> findProjectIdByUserStoryId(Long userStoryId);
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
}
