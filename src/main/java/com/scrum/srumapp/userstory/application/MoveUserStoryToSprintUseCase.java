package com.scrum.srumapp.userstory.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Objects;

public class MoveUserStoryToSprintUseCase {
    private final UserStoryRepositoryPort userStoryRepositoryPort;
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;

    public MoveUserStoryToSprintUseCase(
            UserStoryRepositoryPort userStoryRepositoryPort,
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort
    ) {
        this.userStoryRepositoryPort = Objects.requireNonNull(userStoryRepositoryPort);
        this.sprintBacklogRepositoryPort = Objects.requireNonNull(sprintBacklogRepositoryPort);
    }

    @Transactional
    public UserStory execute(Input input) {
        UserStory userStory = userStoryRepositoryPort.findById(input.userStoryId)
                .orElseThrow(() -> new NoSuchElementException("UserStory not found with id: " + input.userStoryId));

        // Remove from current sprint if it's in one
        if (userStory.getSprintBacklog() != null) {
            SprintBacklog currentSprint = sprintBacklogRepositoryPort.findById(
                    userStory.getSprintBacklog().getId())
                    .orElse(null);
            if (currentSprint != null) {
                currentSprint.removeUserStory(userStory);
                sprintBacklogRepositoryPort.save(currentSprint);
            }
        }

        // Add to new sprint
        if (input.targetSprintId != null) {
            SprintBacklog targetSprint = sprintBacklogRepositoryPort.findById(input.targetSprintId)
                    .orElseThrow(() -> new NoSuchElementException("SprintBacklog not found with id: " + input.targetSprintId));
            targetSprint.addUserStory(userStory);
            sprintBacklogRepositoryPort.save(targetSprint);
        } else {
            // Remove from sprint (set to null)
            userStory.setSprintBacklog(null);
        }

        return userStoryRepositoryPort.save(userStory);
    }

    public static record Input(
            Long userStoryId,
            Long targetSprintId  // null to remove from sprint
    ) {}
}
