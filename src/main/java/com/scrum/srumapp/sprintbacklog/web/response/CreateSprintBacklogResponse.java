package com.scrum.srumapp.sprintbacklog.web.response;

import java.util.Date;

public record CreateSprintBacklogResponse(
        Long id,
        String name,
        Date startDate,
        Date endDate,
        String status,
        Long projectId
) {}
