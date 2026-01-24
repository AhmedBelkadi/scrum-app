package com.scrum.srumapp.epic.domain;

import com.scrum.srumapp.epic.domain.model.Epic;

import java.util.List;
import java.util.Optional;

public interface EpicRepositoryPort {
    Epic save(Epic epic);
    
    Optional<Epic> findById(Long id);
    
    List<Epic> findAll();
    
    void deleteById(Long id);
    
    boolean existsById(Long id);
}
