package com.scrum.srumapp.productbacklog.application;

import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class AddUserStoryToProductBacklogUseCase {
    private final ProductBacklogRepositoryPort productBacklogRepositoryPort;
    private final UserStoryRepositoryPort userStoryRepositoryPort;

    public AddUserStoryToProductBacklogUseCase(
            ProductBacklogRepositoryPort productBacklogRepositoryPort,
            UserStoryRepositoryPort userStoryRepositoryPort
    ) {
        this.productBacklogRepositoryPort = productBacklogRepositoryPort;
        this.userStoryRepositoryPort = userStoryRepositoryPort;
    }

    @Transactional
    public ProductBacklog execute(Input input) {
        ProductBacklog productBacklog = productBacklogRepositoryPort.findById(input.productBacklogId)
                .orElseThrow(() -> new NoSuchElementException("ProductBacklog not found with id: " + input.productBacklogId));

        UserStory userStory = userStoryRepositoryPort.findById(input.userStoryId)
                .orElseThrow(() -> new NoSuchElementException("UserStory not found with id: " + input.userStoryId));

        productBacklog.addUserStory(userStory);
        // Save UserStory to persist the product_backlog_id
        userStoryRepositoryPort.save(userStory);
        return productBacklogRepositoryPort.save(productBacklog);
    }

    public static record Input(
            Long productBacklogId,
            Long userStoryId
    ) {}
}
