package com.scrum.srumapp.projectmember.web.request;

import com.scrum.srumapp.user.domain.model.UserRole;
import jakarta.validation.constraints.NotNull;

public record UpdateProjectMemberRoleRequest(
        @NotNull(message = "New role is required")
        UserRole newRole
) {}
