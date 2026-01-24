package com.scrum.srumapp.project.web.response;

import java.util.Date;

public record CreateProjectResponse(
        Long id,
        String name,
        String description,
        Date startDate,
        Date endDate,
        String status,
        Integer sprintDurationDays
) {}
