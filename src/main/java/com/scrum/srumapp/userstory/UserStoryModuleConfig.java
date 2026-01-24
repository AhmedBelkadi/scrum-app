package com.scrum.srumapp.userstory;

import com.scrum.srumapp.userstory.application.CreateUserStoryUseCase;
import com.scrum.srumapp.userstory.application.DeleteUserStoryUseCase;
import com.scrum.srumapp.userstory.application.GetUserStoryUseCase;
import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.userstory.application.MoveUserStoryToSprintUseCase;
import com.scrum.srumapp.userstory.application.UpdateUserStoryUseCase;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.infrastructure.repository.UserStoryRepositoryAdapter;
import com.scrum.srumapp.userstory.infrastructure.repository.UserStorySpringDataRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class UserStoryModuleConfig {

    // ---------- Repository Port Wiring ----------
    
    @Bean
    public UserStoryRepositoryPort userStoryRepositoryPort(
            UserStorySpringDataRepository jpaRepo,
            com.scrum.srumapp.userstory.infrastructure.mapper.UserStoryMapper mapper,
            com.scrum.srumapp.epic.domain.EpicRepositoryPort epicRepositoryPort,
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort,
            @Lazy com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort productBacklogRepositoryPort,
            jakarta.persistence.EntityManager entityManager
    ) {
        return new UserStoryRepositoryAdapter(jpaRepo, mapper, epicRepositoryPort, sprintBacklogRepositoryPort, productBacklogRepositoryPort, entityManager);
    }

    // ---------- USE CASES ----------
    @Bean
    public CreateUserStoryUseCase createUserStoryUseCase(UserStoryRepositoryPort repo) {
        return new CreateUserStoryUseCase(repo);
    }

    @Bean
    public GetUserStoryUseCase getUserStoryUseCase(UserStoryRepositoryPort repo) {
        return new GetUserStoryUseCase(repo);
    }

    @Bean
    public UpdateUserStoryUseCase updateUserStoryUseCase(
            UserStoryRepositoryPort repo,
            com.scrum.srumapp.userstoryhistory.domain.service.UserStoryHistoryService userStoryHistoryService
    ) {
        return new UpdateUserStoryUseCase(repo, userStoryHistoryService);
    }

    @Bean
    public DeleteUserStoryUseCase deleteUserStoryUseCase(UserStoryRepositoryPort repo) {
        return new DeleteUserStoryUseCase(repo);
    }

    @Bean
    public MoveUserStoryToSprintUseCase moveUserStoryToSprintUseCase(
            UserStoryRepositoryPort userStoryRepositoryPort,
            SprintBacklogRepositoryPort sprintBacklogRepositoryPort
    ) {
        return new MoveUserStoryToSprintUseCase(userStoryRepositoryPort, sprintBacklogRepositoryPort);
    }
}