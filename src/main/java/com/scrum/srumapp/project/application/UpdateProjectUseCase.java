package com.scrum.srumapp.project.application;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.NoSuchElementException;

public class UpdateProjectUseCase {
    private final ProjectRepositoryPort repo;

    public UpdateProjectUseCase(ProjectRepositoryPort repo) {
        this.repo = repo;
    }

    @Transactional
    public Project execute(Input input) {
        Project project = repo.findById(input.id)
                .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + input.id));

        if (input.name != null && !input.name.isBlank()) {
            project.setName(input.name);
        }
        if (input.description != null) {
            project.setDescription(input.description);
        }
        if (input.startDate != null) {
            project.setStartDate(input.startDate);
        }
        if (input.endDate != null) {
            project.setEndDate(input.endDate);
        }
        if (input.status != null && !input.status.isBlank()) {
            project.setStatus(input.status);
        }
        if (input.sprintDurationDays != null) {
            project.setSprintDurationDays(input.sprintDurationDays);
        }

        return repo.save(project);
    }

    public static record Input(
            Long id,
            String name,
            String description,
            Date startDate,
            Date endDate,
            String status,
            Integer sprintDurationDays
    ) {}
}
