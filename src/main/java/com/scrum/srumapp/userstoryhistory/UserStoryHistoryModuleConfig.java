package com.scrum.srumapp.userstoryhistory;

import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.userstoryhistory.application.GetUserStoryHistoryUseCase;
import com.scrum.srumapp.userstoryhistory.domain.UserStoryHistoryRepositoryPort;
import com.scrum.srumapp.userstoryhistory.domain.service.UserStoryHistoryService;
import com.scrum.srumapp.userstoryhistory.infrastructure.mapper.UserStoryHistoryMapper;
import com.scrum.srumapp.userstoryhistory.infrastructure.repository.UserStoryHistoryRepositoryAdapter;
import com.scrum.srumapp.userstoryhistory.infrastructure.repository.UserStoryHistorySpringDataRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserStoryHistoryModuleConfig {

    @Bean
    public UserStoryHistoryRepositoryPort userStoryHistoryRepositoryPort(
            UserStoryHistorySpringDataRepository springDataRepository,
            UserStoryHistoryMapper mapper,
            jakarta.persistence.EntityManager entityManager
    ) {
        return new UserStoryHistoryRepositoryAdapter(springDataRepository, mapper, entityManager);
    }

    @Bean
    public UserStoryHistoryService userStoryHistoryService(
            UserStoryHistoryRepositoryPort userStoryHistoryRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        return new UserStoryHistoryService(userStoryHistoryRepositoryPort, userRepositoryPort);
    }

    @Bean
    public GetUserStoryHistoryUseCase getUserStoryHistoryUseCase(UserStoryHistoryRepositoryPort userStoryHistoryRepositoryPort) {
        return new GetUserStoryHistoryUseCase(userStoryHistoryRepositoryPort);
    }
}
