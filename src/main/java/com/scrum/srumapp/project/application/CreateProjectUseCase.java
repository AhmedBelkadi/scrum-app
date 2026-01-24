package com.scrum.srumapp.project.application;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.projectmember.application.AddProjectMemberUseCase;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.domain.model.UserRole;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

public class CreateProjectUseCase {
    private final ProjectRepositoryPort repo;
    private final AddProjectMemberUseCase addProjectMemberUseCase;
    private final UserRepositoryPort userRepositoryPort;

    public CreateProjectUseCase(
            ProjectRepositoryPort repo,
            AddProjectMemberUseCase addProjectMemberUseCase,
            UserRepositoryPort userRepositoryPort
    ) {
        this.repo = Objects.requireNonNull(repo, "ProjectRepositoryPort cannot be null");
        this.addProjectMemberUseCase = Objects.requireNonNull(addProjectMemberUseCase);
        this.userRepositoryPort = Objects.requireNonNull(userRepositoryPort);
    }

    @Transactional
    public Project execute(Input input) {
        Date startDate = input.startDate != null ? input.startDate : new Date();
        Date endDate = input.endDate != null ? input.endDate : new Date(System.currentTimeMillis() + 86400000L * 90); // Default 90 days

        Project project = new Project(
                input.name,
                input.description,
                startDate,
                endDate
        );

        if (input.sprintDurationDays != null) {
            project.setSprintDurationDays(input.sprintDurationDays);
        }

        Project saved = repo.save(project);

        // Auto-inscription: Add creator as project member
        if (input.creatorEmail != null && !input.creatorEmail.isBlank()) {
            Optional<User> creator = userRepositoryPort.findByEmail(input.creatorEmail);
            if (creator.isPresent()) {
                UserRole creatorRole = creator.get().getRole(); // Use user's global role as default
                try {
                    addProjectMemberUseCase.execute(new AddProjectMemberUseCase.Input(
                            creator.get().getId(),
                            saved.getId(),
                            creatorRole
                    ));
                } catch (IllegalStateException e) {
                    // Member already exists, ignore
                }
            }
        }

        return saved;
    }

    public static record Input(
            String name,
            String description,
            Date startDate,
            Date endDate,
            Integer sprintDurationDays,
            String creatorEmail  // Email of the user creating the project
    ) {}
}
