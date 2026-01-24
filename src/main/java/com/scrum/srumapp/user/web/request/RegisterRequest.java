package com.scrum.srumapp.user.web.request;

import com.scrum.srumapp.user.domain.model.UserRole;

public record RegisterRequest(
        String email,
        String password,
        String firstName,
        String lastName,
        UserRole role
) {}
