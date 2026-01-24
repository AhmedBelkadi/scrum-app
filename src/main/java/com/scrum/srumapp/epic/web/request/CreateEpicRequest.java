package com.scrum.srumapp.epic.web.request;

public record CreateEpicRequest(
        String title,
        String description
) {}
