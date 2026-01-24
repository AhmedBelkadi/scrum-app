package com.scrum.srumapp.sprintbacklog;

import com.scrum.srumapp.sprintbacklog.application.AddUserStoryToSprintUseCase;
import com.scrum.srumapp.sprintbacklog.application.CloseSprintUseCase;
import com.scrum.srumapp.sprintbacklog.application.CreateSprintBackLogUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetSprintBacklogUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetSprintBurndownUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetSprintHistoryUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetTeamVelocityMetricsUseCase;
import com.scrum.srumapp.sprintbacklog.application.StartSprintUseCase;
import com.scrum.srumapp.sprintbacklog.application.TrackSprintProgressUseCase;
import com.scrum.srumapp.sprintbacklog.domain.SprintBacklogRepositoryPort;
import com.scrum.srumapp.sprintbacklog.infrastructure.repository.SprintBacklogRepositoryAdapter;
import com.scrum.srumapp.sprintbacklog.infrastructure.repository.SprintBacklogSpringDataRepository;
import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SprintBacklogModuleConfig {

    // ---------- Repository Port Wiring ----------
    @Bean
    public SprintBacklogRepositoryPort sprintBacklogRepositoryPort(
            SprintBacklogSpringDataRepository jpaRepo,
            com.scrum.srumapp.sprintbacklog.infrastructure.mapper.SprintBacklogMapper mapper,
            com.scrum.srumapp.project.domain.ProjectRepositoryPort projectRepositoryPort,
            jakarta.persistence.EntityManager entityManager
    ) {
        return new SprintBacklogRepositoryAdapter(jpaRepo, mapper, projectRepositoryPort, entityManager);
    }

    // ---------- USE CASES ----------
    @Bean
    public CreateSprintBackLogUseCase createSprintBackLogUseCase(
            SprintBacklogRepositoryPort repo,
            com.scrum.srumapp.project.domain.ProjectRepositoryPort projectRepo
    ) {
        return new CreateSprintBackLogUseCase(repo, projectRepo);
    }

    @Bean
    public GetSprintBacklogUseCase getSprintBacklogUseCase(
            SprintBacklogRepositoryPort repo
    ) {
        return new GetSprintBacklogUseCase(repo);
    }

    @Bean
    public StartSprintUseCase startSprintUseCase(
            SprintBacklogRepositoryPort repo
    ) {
        return new StartSprintUseCase(repo);
    }

    @Bean
    public CloseSprintUseCase closeSprintUseCase(
            SprintBacklogRepositoryPort repo
    ) {
        return new CloseSprintUseCase(repo);
    }

    @Bean
    public AddUserStoryToSprintUseCase addUserStoryToSprintUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepo,
            UserStoryRepositoryPort userStoryRepo
    ) {
        return new AddUserStoryToSprintUseCase(sprintBacklogRepo, userStoryRepo);
    }

    @Bean
    public TrackSprintProgressUseCase trackSprintProgressUseCase(
            SprintBacklogRepositoryPort repo
    ) {
        return new TrackSprintProgressUseCase(repo);
    }

    @Bean
    public GetSprintBurndownUseCase getSprintBurndownUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepo,
            TaskRepositoryPort taskRepo
    ) {
        return new GetSprintBurndownUseCase(sprintBacklogRepo, taskRepo);
    }

    @Bean
    public GetSprintHistoryUseCase getSprintHistoryUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepo,
            TaskRepositoryPort taskRepo
    ) {
        return new GetSprintHistoryUseCase(sprintBacklogRepo, taskRepo);
    }

    @Bean
    public GetTeamVelocityMetricsUseCase getTeamVelocityMetricsUseCase(
            SprintBacklogRepositoryPort sprintBacklogRepo,
            TaskRepositoryPort taskRepo
    ) {
        return new GetTeamVelocityMetricsUseCase(sprintBacklogRepo, taskRepo);
    }
}
