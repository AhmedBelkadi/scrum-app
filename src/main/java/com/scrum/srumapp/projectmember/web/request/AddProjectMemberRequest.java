package com.scrum.srumapp.projectmember.web.request;

import com.scrum.srumapp.user.domain.model.UserRole;
import jakarta.validation.constraints.NotNull;

public record AddProjectMemberRequest(
        @NotNull(message = "User ID is required")
        Long userId,
        
        @NotNull(message = "Project ID is required")
        Long projectId,
        
        @NotNull(message = "Role is required")
        UserRole role
) {}
