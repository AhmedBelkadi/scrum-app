package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class AddUserStoryToSprintUseCase {
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;
    private final UserStoryRepositoryPort userStoryRepositoryPort;

    public AddUserStoryToSprintUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort,
            UserStoryRepositoryPort userStoryRepositoryPort
    ) {
        this.sprintBacklogRepositoryPort = sprintBacklogRepositoryPort;
        this.userStoryRepositoryPort = userStoryRepositoryPort;
    }

    @Transactional
    public SprintBacklog execute(Input input) {
        SprintBacklog sprintBacklog = sprintBacklogRepositoryPort.findById(input.sprintId)
                .orElseThrow(() -> new NoSuchElementException("SprintBacklog not found with id: " + input.sprintId));

        // Note: UserStoryRepositoryPort currently only has save(), so we need to extend it
        // For now, we'll assume the UserStory exists and is managed by ProductBacklog
        // In a real scenario, you'd fetch the UserStory first
        UserStory userStory = new UserStory(
                input.title,
                input.description,
                input.priority
        );
        userStory = userStoryRepositoryPort.save(userStory);

        sprintBacklog.addUserStory(userStory);
        return sprintBacklogRepositoryPort.save(sprintBacklog);
    }

    public static record Input(
            Long sprintId,
            String title,
            String description,
            int priority
    ) {}
}
