package com.scrum.srumapp.project.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record CreateProjectRequest(
        @NotBlank String name,
        String description,
        @NotNull Date startDate,
        @NotNull Date endDate,
        Integer sprintDurationDays
) {}
