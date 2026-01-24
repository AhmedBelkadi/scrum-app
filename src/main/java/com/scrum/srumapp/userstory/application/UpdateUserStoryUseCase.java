package com.scrum.srumapp.userstory.application;

import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import com.scrum.srumapp.userstoryhistory.domain.service.UserStoryHistoryService;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

public class UpdateUserStoryUseCase {
    private final UserStoryRepositoryPort repo;
    private final UserStoryHistoryService userStoryHistoryService;
    
    public UpdateUserStoryUseCase(
            UserStoryRepositoryPort repo,
            UserStoryHistoryService userStoryHistoryService
    ) {
        this.repo = repo;
        this.userStoryHistoryService = userStoryHistoryService;
    }

    @Transactional
    public UserStory execute(Input input) {
        UserStory userStory = repo.findById(input.id)
                .orElseThrow(() -> new NoSuchElementException("UserStory not found with id: " + input.id));

        String oldTitle = userStory.getTitle();
        String oldDescription = userStory.getDescription();
        Integer oldPriority = userStory.getPriority();
        List<String> oldAcceptanceCriteria = userStory.getAcceptanceCriteria();

        if (input.title != null && !input.title.equals(oldTitle)) {
            userStory.setTitle(input.title);
            userStoryHistoryService.recordHistory(
                    userStory.getId(),
                    "UPDATE",
                    "title",
                    oldTitle,
                    input.title
            );
        }
        if (input.description != null && !input.description.equals(oldDescription)) {
            userStory.setDescription(input.description);
            userStoryHistoryService.recordHistory(
                    userStory.getId(),
                    "UPDATE",
                    "description",
                    oldDescription,
                    input.description
            );
        }
        if (input.priority != null && !input.priority.equals(oldPriority)) {
            userStory.setPriority(input.priority);
            userStoryHistoryService.recordHistory(
                    userStory.getId(),
                    "UPDATE",
                    "priority",
                    oldPriority != null ? oldPriority.toString() : null,
                    input.priority.toString()
            );
        }
        if (input.acceptanceCriteria != null) {
            userStory.setAcceptanceCriteria(input.acceptanceCriteria);
            userStoryHistoryService.recordHistory(
                    userStory.getId(),
                    "UPDATE",
                    "acceptanceCriteria",
                    oldAcceptanceCriteria != null ? String.join(", ", oldAcceptanceCriteria) : null,
                    String.join(", ", input.acceptanceCriteria)
            );
        }

        return repo.save(userStory);
    }

    public static record Input(
            Long id,
            String title,
            String description,
            Integer priority,
            List<String> acceptanceCriteria
    ) {}
}
