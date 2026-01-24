package com.scrum.srumapp.projectmember.application;

import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Objects;

public class RemoveProjectMemberUseCase {
    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;

    public RemoveProjectMemberUseCase(ProjectMemberRepositoryPort projectMemberRepositoryPort) {
        this.projectMemberRepositoryPort = Objects.requireNonNull(projectMemberRepositoryPort);
    }

    @Transactional
    public void execute(Input input) {
        if (!projectMemberRepositoryPort.existsByUserIdAndProjectId(input.userId, input.projectId)) {
            throw new NoSuchElementException("Project member not found for user id: " + input.userId + " and project id: " + input.projectId);
        }
        projectMemberRepositoryPort.deleteByUserIdAndProjectId(input.userId, input.projectId);
    }

    public static record Input(Long userId, Long projectId) {}
}
