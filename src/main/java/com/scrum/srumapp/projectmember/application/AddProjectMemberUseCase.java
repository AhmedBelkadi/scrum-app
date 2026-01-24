package com.scrum.srumapp.projectmember.application;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.projectmember.domain.model.ProjectMember;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.domain.model.UserRole;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Objects;

public class AddProjectMemberUseCase {
    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final ProjectRepositoryPort projectRepositoryPort;

    public AddProjectMemberUseCase(
            ProjectMemberRepositoryPort projectMemberRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            ProjectRepositoryPort projectRepositoryPort
    ) {
        this.projectMemberRepositoryPort = Objects.requireNonNull(projectMemberRepositoryPort);
        this.userRepositoryPort = Objects.requireNonNull(userRepositoryPort);
        this.projectRepositoryPort = Objects.requireNonNull(projectRepositoryPort);
    }

    @Transactional
    public ProjectMember execute(Input input) {
        // Check if member already exists
        if (projectMemberRepositoryPort.existsByUserIdAndProjectId(input.userId, input.projectId)) {
            throw new IllegalStateException("User is already a member of this project");
        }

        User user = userRepositoryPort.findById(input.userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + input.userId));

        Project project = projectRepositoryPort.findById(input.projectId)
                .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + input.projectId));

        UserRole role = input.role != null ? input.role : UserRole.DEVELOPER; // Default role

        ProjectMember projectMember = new ProjectMember(user, project, role);
        return projectMemberRepositoryPort.save(projectMember);
    }

    public static record Input(
            Long userId,
            Long projectId,
            UserRole role
    ) {}
}
