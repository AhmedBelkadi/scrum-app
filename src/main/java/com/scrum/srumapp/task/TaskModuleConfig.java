package com.scrum.srumapp.task;

import com.scrum.srumapp.task.application.AssignTaskToDeveloperUseCase;
import com.scrum.srumapp.task.application.CreateTaskUseCase;
import com.scrum.srumapp.task.application.GetTaskUseCase;
import com.scrum.srumapp.task.application.UpdateTaskStatusUseCase;
import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.task.infrastructure.mapper.TaskMapper;
import com.scrum.srumapp.task.infrastructure.repository.TaskRepositoryAdapter;
import com.scrum.srumapp.task.infrastructure.repository.TaskSpringDataRepository;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TaskModuleConfig {

    // ---------- Repository Port Wiring ----------
    @Bean
    public TaskRepositoryPort taskRepositoryPort(
            TaskSpringDataRepository jpaRepo,
            TaskMapper mapper,
            UserStoryRepositoryPort userStoryRepo,
            UserRepositoryPort userRepo,
            EntityManager entityManager
    ) {
        return new TaskRepositoryAdapter(jpaRepo, mapper, userStoryRepo, userRepo, entityManager);
    }

    // ---------- USE CASES ----------
    @Bean
    public CreateTaskUseCase createTaskUseCase(
            TaskRepositoryPort taskRepo,
            com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort userStoryRepo
    ) {
        return new CreateTaskUseCase(taskRepo, userStoryRepo);
    }

    @Bean
    public GetTaskUseCase getTaskUseCase(
            TaskRepositoryPort taskRepo
    ) {
        return new GetTaskUseCase(taskRepo);
    }

    @Bean
    public UpdateTaskStatusUseCase updateTaskStatusUseCase(
            TaskRepositoryPort repo,
            com.scrum.srumapp.taskhistory.domain.service.TaskHistoryService taskHistoryService
    ) {
        return new UpdateTaskStatusUseCase(repo, taskHistoryService);
    }

    @Bean
    public AssignTaskToDeveloperUseCase assignTaskToDeveloperUseCase(
            TaskRepositoryPort taskRepo,
            com.scrum.srumapp.user.domain.UserRepositoryPort userRepo,
            com.scrum.srumapp.taskhistory.domain.service.TaskHistoryService taskHistoryService
    ) {
        return new AssignTaskToDeveloperUseCase(taskRepo, userRepo, taskHistoryService);
    }
}
