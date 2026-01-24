package com.scrum.srumapp.productbacklog.web.response;

public record CreateProductBacklogResponse(
        Long id,
        String name,
        Long projectId
) {}
