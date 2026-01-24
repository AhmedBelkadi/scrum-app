package com.scrum.srumapp.user.web.response;

import com.scrum.srumapp.user.domain.model.UserRole;

public record LoginResponse(
        String token,
        Long userId,
        String email,
        String firstName,
        String lastName,
        UserRole role
) {}
