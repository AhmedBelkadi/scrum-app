package com.scrum.srumapp.epic.web.response;

public record UpdateEpicResponse(
        Long id,
        String title,
        String description
) {}
