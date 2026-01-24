package com.scrum.srumapp.sprintbacklog.application;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.NoSuchElementException;
import java.util.Objects;

public class CreateSprintBackLogUseCase {
    private final SprintBacklogRepositoryPort sprintBacklogRepositoryPort;
    private final ProjectRepositoryPort projectRepositoryPort;

    public CreateSprintBackLogUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort,
            ProjectRepositoryPort projectRepositoryPort
    ) {
        this.sprintBacklogRepositoryPort = Objects.requireNonNull(sprintBacklogRepositoryPort);
        this.projectRepositoryPort = Objects.requireNonNull(projectRepositoryPort);
    }

    @Transactional
    public SprintBacklog execute(Input input) {
        SprintBacklog sprintBacklog = new SprintBacklog(
                input.name,
                input.startDate,
                input.endDate
        );

        if (input.projectId != null) {
            Project project = projectRepositoryPort.findById(input.projectId)
                    .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + input.projectId));
            sprintBacklog.setProject(project);
        }

        return sprintBacklogRepositoryPort.save(sprintBacklog);
    }

    public static record Input(
            String name,
            Date startDate,
            Date endDate,
            Long projectId
    ) {}
}
