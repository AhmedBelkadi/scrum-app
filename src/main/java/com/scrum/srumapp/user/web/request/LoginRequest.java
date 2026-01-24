package com.scrum.srumapp.user.web.request;

public record LoginRequest(
        String email,
        String password
) {}
