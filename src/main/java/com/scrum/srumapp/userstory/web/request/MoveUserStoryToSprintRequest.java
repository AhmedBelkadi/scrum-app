package com.scrum.srumapp.userstory.web.request;

public record MoveUserStoryToSprintRequest(
        Long targetSprintId  // null to remove from sprint
) {}
