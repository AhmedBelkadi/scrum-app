package com.scrum.srumapp.user.web.response;

import com.scrum.srumapp.user.domain.model.UserRole;

public record RegisterResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        UserRole role
) {}
