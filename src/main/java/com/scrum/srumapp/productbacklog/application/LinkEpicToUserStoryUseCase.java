package com.scrum.srumapp.productbacklog.application;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.epic.domain.model.Epic;
import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class LinkEpicToUserStoryUseCase {
    private final ProductBacklogRepositoryPort productBacklogRepositoryPort;
    private final EpicRepositoryPort epicRepositoryPort;
    private final UserStoryRepositoryPort userStoryRepositoryPort;

    public LinkEpicToUserStoryUseCase(
            ProductBacklogRepositoryPort productBacklogRepositoryPort,
            EpicRepositoryPort epicRepositoryPort,
            UserStoryRepositoryPort userStoryRepositoryPort
    ) {
        this.productBacklogRepositoryPort = productBacklogRepositoryPort;
        this.epicRepositoryPort = epicRepositoryPort;
        this.userStoryRepositoryPort = userStoryRepositoryPort;
    }

    @Transactional
    public UserStory execute(Input input) {
        ProductBacklog productBacklog = productBacklogRepositoryPort.findById(input.productBacklogId)
                .orElseThrow(() -> new NoSuchElementException("ProductBacklog not found with id: " + input.productBacklogId));

        Epic epic = epicRepositoryPort.findById(input.epicId)
                .orElseThrow(() -> new NoSuchElementException("Epic not found with id: " + input.epicId));

        // Find UserStory directly from repository instead of from ProductBacklog
        UserStory userStory = userStoryRepositoryPort.findById(input.userStoryId)
                .orElseThrow(() -> new NoSuchElementException("UserStory not found with id: " + input.userStoryId));

        // Link UserStory to Epic (bidirectional relationship)
        userStory.setEpic(epic);
        epic.addUserStory(userStory);

        // Ensure Epic is in ProductBacklog's epics list
        if (!productBacklog.getEpics().contains(epic)) {
            productBacklog.addEpic(epic);
        }

        // Save all entities to persist the relationship
        // CRITICAL: Must save UserStory to persist epic_id in database
        UserStory savedUserStory = userStoryRepositoryPort.save(userStory);
        epicRepositoryPort.save(epic);
        productBacklogRepositoryPort.save(productBacklog);

        return savedUserStory;
    }

    public static record Input(
            Long productBacklogId,
            Long userStoryId,
            Long epicId
    ) {}
}
