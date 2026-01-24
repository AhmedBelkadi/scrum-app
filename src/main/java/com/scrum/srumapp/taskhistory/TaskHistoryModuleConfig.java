package com.scrum.srumapp.taskhistory;

import com.scrum.srumapp.taskhistory.application.GetTaskHistoryUseCase;
import com.scrum.srumapp.taskhistory.domain.TaskHistoryRepositoryPort;
import com.scrum.srumapp.taskhistory.domain.service.TaskHistoryService;
import com.scrum.srumapp.taskhistory.infrastructure.mapper.TaskHistoryMapper;
import com.scrum.srumapp.taskhistory.infrastructure.repository.TaskHistoryRepositoryAdapter;
import com.scrum.srumapp.taskhistory.infrastructure.repository.TaskHistorySpringDataRepository;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TaskHistoryModuleConfig {

    @Bean
    public TaskHistoryRepositoryPort taskHistoryRepositoryPort(
            TaskHistorySpringDataRepository springDataRepository,
            TaskHistoryMapper mapper,
            jakarta.persistence.EntityManager entityManager
    ) {
        return new TaskHistoryRepositoryAdapter(springDataRepository, mapper, entityManager);
    }

    @Bean
    public TaskHistoryService taskHistoryService(
            TaskHistoryRepositoryPort taskHistoryRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        return new TaskHistoryService(taskHistoryRepositoryPort, userRepositoryPort);
    }

    @Bean
    public GetTaskHistoryUseCase getTaskHistoryUseCase(TaskHistoryRepositoryPort taskHistoryRepositoryPort) {
        return new GetTaskHistoryUseCase(taskHistoryRepositoryPort);
    }
}
