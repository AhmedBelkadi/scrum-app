package com.scrum.srumapp.epic.web.response;

public record CreateEpicResponse(
        Long id,
        String title,
        String description
) {}
