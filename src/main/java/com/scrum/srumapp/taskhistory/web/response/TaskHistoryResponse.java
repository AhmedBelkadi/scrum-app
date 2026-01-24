package com.scrum.srumapp.taskhistory.web.response;

import java.util.Date;

public record TaskHistoryResponse(
        Long id,
        Long taskId,
        String action,
        String fieldName,
        String oldValue,
        String newValue,
        Long changedByUserId,
        Date changedAt
) {}
