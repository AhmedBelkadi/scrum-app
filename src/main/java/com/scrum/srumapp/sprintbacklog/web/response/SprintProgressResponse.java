package com.scrum.srumapp.sprintbacklog.web.response;

import java.util.Map;

public record SprintProgressResponse(
        Long sprintId,
        String sprintName,
        String status,
        int totalUserStories,
        int doneUserStories,
        int inProgressUserStories,
        int toDoUserStories,
        Map<String, Integer> taskStatusCount
) {}
