package com.scrum.srumapp.productbacklog.web.response;

public record ProductBacklogResponse(
        Long id,
        String name,
        Long projectId
) {}
