package com.scrum.srumapp.projectmember.application;

import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.projectmember.domain.model.ProjectMember;
import com.scrum.srumapp.user.domain.model.UserRole;

import java.util.List;
import java.util.Objects;

public class GetProjectMembersUseCase {
    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;

    public GetProjectMembersUseCase(ProjectMemberRepositoryPort projectMemberRepositoryPort) {
        this.projectMemberRepositoryPort = Objects.requireNonNull(projectMemberRepositoryPort);
    }

    public List<ProjectMember> getByProjectId(Long projectId) {
        return projectMemberRepositoryPort.findByProjectId(projectId);
    }

    public List<ProjectMember> getByProjectIdAndRole(Long projectId, UserRole role) {
        return projectMemberRepositoryPort.findByProjectIdAndRole(projectId, role);
    }

    public List<ProjectMember> getByUserId(Long userId) {
        return projectMemberRepositoryPort.findByUserId(userId);
    }
}
