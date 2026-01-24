package com.scrum.srumapp.productbacklog.web.request;

import jakarta.validation.constraints.NotBlank;

public record CreateProductBacklogRequest(
        @NotBlank String name,
        Long projectId
) {}
