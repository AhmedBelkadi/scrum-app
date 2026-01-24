package com.scrum.srumapp.projectmember.application;

import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.projectmember.domain.model.ProjectMember;
import com.scrum.srumapp.user.domain.model.UserRole;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Objects;

public class UpdateProjectMemberRoleUseCase {
    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;

    public UpdateProjectMemberRoleUseCase(ProjectMemberRepositoryPort projectMemberRepositoryPort) {
        this.projectMemberRepositoryPort = Objects.requireNonNull(projectMemberRepositoryPort);
    }

    @Transactional
    public ProjectMember execute(Input input) {
        ProjectMember projectMember = projectMemberRepositoryPort
                .findByUserIdAndProjectId(input.userId, input.projectId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Project member not found for user id: " + input.userId + " and project id: " + input.projectId));

        projectMember.changeRole(input.newRole);
        return projectMemberRepositoryPort.save(projectMember);
    }

    public static record Input(
            Long userId,
            Long projectId,
            UserRole newRole
    ) {}
}
