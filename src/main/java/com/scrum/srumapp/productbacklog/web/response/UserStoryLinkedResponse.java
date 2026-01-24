package com.scrum.srumapp.productbacklog.web.response;

import java.util.List;

public record UserStoryLinkedResponse(
        Long id,
        String title,
        String description,
        int priority,
        String status,
        List<String> acceptanceCriteria,
        Long epicId
) {}
