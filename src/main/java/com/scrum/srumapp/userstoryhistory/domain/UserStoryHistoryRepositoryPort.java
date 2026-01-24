package com.scrum.srumapp.userstoryhistory.domain;

import com.scrum.srumapp.userstoryhistory.domain.model.UserStoryHistory;

import java.util.List;

public interface UserStoryHistoryRepositoryPort {
    UserStoryHistory save(UserStoryHistory userStoryHistory);
    List<UserStoryHistory> findByUserStoryId(Long userStoryId);
}
