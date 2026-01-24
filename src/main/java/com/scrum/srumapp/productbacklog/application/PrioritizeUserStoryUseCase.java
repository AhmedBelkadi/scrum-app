package com.scrum.srumapp.productbacklog.application;

import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.productbacklog.domain.service.PrioritizationService;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class PrioritizeUserStoryUseCase {
    private final ProductBacklogRepositoryPort productBacklogRepositoryPort;
    private final PrioritizationService prioritizationService;

    public PrioritizeUserStoryUseCase(
            ProductBacklogRepositoryPort productBacklogRepositoryPort,
            PrioritizationService prioritizationService
    ) {
        this.productBacklogRepositoryPort = productBacklogRepositoryPort;
        this.prioritizationService = prioritizationService;
    }

    @Transactional
    public UserStory execute(Input input) {
        ProductBacklog productBacklog = productBacklogRepositoryPort.findById(input.productBacklogId)
                .orElseThrow(() -> new NoSuchElementException("ProductBacklog not found with id: " + input.productBacklogId));

        UserStory userStory = productBacklog.getUserStories().stream()
                .filter(us -> us.getId().equals(input.userStoryId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("UserStory not found with id: " + input.userStoryId));

        PrioritizationService.PrioritizationCriteria criteria = new PrioritizationService.PrioritizationCriteria(
                input.businessValue,
                input.effort,
                input.urgency,
                input.risk,
                input.hasDependencies,
                input.moSCoW
        );

        prioritizationService.prioritizeUserStory(userStory, criteria);

        productBacklogRepositoryPort.save(productBacklog);
        return userStory;
    }

    public static record Input(
            Long productBacklogId,
            Long userStoryId,
            int businessValue,
            int effort,
            int urgency,
            int risk,
            boolean hasDependencies,
            PrioritizationService.MoSCoW moSCoW
    ) {}
}
