package com.scrum.srumapp.sprintbacklog.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record CreateSprintBacklogRequest(
        @NotBlank String name,
        @NotNull Date startDate,
        @NotNull Date endDate,
        Long projectId
) {}
