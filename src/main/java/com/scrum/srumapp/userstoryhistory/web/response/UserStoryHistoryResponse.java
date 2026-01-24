package com.scrum.srumapp.userstoryhistory.web.response;

import java.util.Date;

public record UserStoryHistoryResponse(
        Long id,
        Long userStoryId,
        String action,
        String fieldName,
        String oldValue,
        String newValue,
        Long changedByUserId,
        Date changedAt
) {}
