package com.scrum.srumapp.userstory.web.request;

import java.util.List;

public record UpdateUserStoryRequest(
        String title,
        String description,
        Integer priority,
        List<String> acceptanceCriteria
) {}
