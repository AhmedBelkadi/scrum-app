package com.scrum.srumapp.userstory.web.request;

import java.util.List;

public record CreateUserStoryRequest(
        String title,
        String description,
        int storyPoints,
        List<String> acceptanceCriteria
) {}
