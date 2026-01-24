package com.scrum.srumapp.productbacklog.web.request;

import com.scrum.srumapp.productbacklog.domain.service.PrioritizationService;

public record PrioritizeUserStoryRequest(
        int businessValue,
        int effort,
        int urgency,
        int risk,
        boolean hasDependencies,
        PrioritizationService.MoSCoW moSCoW
) {}
