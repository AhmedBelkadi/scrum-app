package com.scrum.srumapp.productbacklog.web.request;

public record LinkEpicToUserStoryRequest(
        Long epicId,
        Long userStoryId
) {}
