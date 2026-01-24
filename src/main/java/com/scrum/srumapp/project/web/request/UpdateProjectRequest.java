package com.scrum.srumapp.project.web.request;

import java.util.Date;

public record UpdateProjectRequest(
        String name,
        String description,
        Date startDate,
        Date endDate,
        String status,
        Integer sprintDurationDays
) {}
