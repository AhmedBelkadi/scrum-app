package com.scrum.srumapp.userstory.application;

import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class CreateUserStoryUseCase {
    private final UserStoryRepositoryPort repository;

    public CreateUserStoryUseCase(UserStoryRepositoryPort repository) {
        this.repository = repository;
    }

    @Transactional
    public UserStory execute(Input input) {
        // 1. Create domain object (business model)
        UserStory newStory = new UserStory(
                input.title,
                input.description,
                input.storyPoints
        );

        // 2. Add acceptance criteria if provided
        if (input.acceptanceCriteria != null && !input.acceptanceCriteria.isEmpty()) {
            newStory.setAcceptanceCriteria(input.acceptanceCriteria);
        }

        // 3. Save using repository port
        return repository.save(newStory);
    }

    public static record Input(
            String title,
            String description,
            int storyPoints,
            List<String> acceptanceCriteria
    ) {}
    
}
