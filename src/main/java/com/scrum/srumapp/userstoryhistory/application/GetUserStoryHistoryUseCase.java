package com.scrum.srumapp.userstoryhistory.application;

import com.scrum.srumapp.userstoryhistory.domain.UserStoryHistoryRepositoryPort;
import com.scrum.srumapp.userstoryhistory.domain.model.UserStoryHistory;

import java.util.List;
import java.util.Objects;

public class GetUserStoryHistoryUseCase {
    private final UserStoryHistoryRepositoryPort userStoryHistoryRepositoryPort;

    public GetUserStoryHistoryUseCase(UserStoryHistoryRepositoryPort userStoryHistoryRepositoryPort) {
        this.userStoryHistoryRepositoryPort = Objects.requireNonNull(userStoryHistoryRepositoryPort);
    }

    public List<UserStoryHistory> execute(Long userStoryId) {
        return userStoryHistoryRepositoryPort.findByUserStoryId(userStoryId);
    }
}
