package com.scrum.srumapp.projectmember.web.response;

import com.scrum.srumapp.user.domain.model.UserRole;

import java.util.Date;

public record ProjectMemberResponse(
        Long id,
        Long userId,
        String userEmail,
        String userName,
        Long projectId,
        String projectName,
        UserRole role,
        Date joinedAt
) {}
