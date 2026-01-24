package com.scrum.srumapp.userstory.web.response;

import java.util.List;

public record CreateUserStoryResponse(
        Long id,
        String title,
        String description,
        int priority,
        String status,
        List<String> acceptanceCriteria
) {}