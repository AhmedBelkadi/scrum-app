package com.scrum.srumapp.userstoryhistory.domain.service;

import com.scrum.srumapp.shared.domain.service.CurrentUserService;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.userstoryhistory.domain.UserStoryHistoryRepositoryPort;
import com.scrum.srumapp.userstoryhistory.domain.model.UserStoryHistory;

import java.util.Objects;

public class UserStoryHistoryService {
    private final UserStoryHistoryRepositoryPort userStoryHistoryRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public UserStoryHistoryService(
            UserStoryHistoryRepositoryPort userStoryHistoryRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        this.userStoryHistoryRepositoryPort = Objects.requireNonNull(userStoryHistoryRepositoryPort);
        this.userRepositoryPort = Objects.requireNonNull(userRepositoryPort);
    }

    public void recordHistory(Long userStoryId, String action, String fieldName, String oldValue, String newValue) {
        Long changedByUserId = CurrentUserService.getCurrentUserEmail()
                .flatMap(userRepositoryPort::findByEmail)
                .map(user -> user.getId())
                .orElse(null);
        
        UserStoryHistory history = new UserStoryHistory(userStoryId, action, fieldName, oldValue, newValue, changedByUserId);
        userStoryHistoryRepositoryPort.save(history);
    }
}
