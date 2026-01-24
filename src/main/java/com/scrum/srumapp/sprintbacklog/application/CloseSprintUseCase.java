package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class CloseSprintUseCase {
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;

    public CloseSprintUseCase(SprintBacklogRepositoryPort sprintBacklogRepositoryPort) {
        this.sprintBacklogRepositoryPort = sprintBacklogRepositoryPort;
    }

    @Transactional
    public SprintBacklog execute(Long sprintId) {
        SprintBacklog sprintBacklog = sprintBacklogRepositoryPort.findById(sprintId)
                .orElseThrow(() -> new NoSuchElementException("SprintBacklog not found with id: " + sprintId));

        sprintBacklog.close();
        return sprintBacklogRepositoryPort.save(sprintBacklog);
    }
}
