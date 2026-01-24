package com.scrum.srumapp.epic;

import com.scrum.srumapp.epic.application.CreateEpicUseCase;
import com.scrum.srumapp.epic.application.DeleteEpicUseCase;
import com.scrum.srumapp.epic.application.GetEpicUseCase;
import com.scrum.srumapp.epic.application.UpdateEpicUseCase;
import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.epic.infrastructure.repository.EpicRepositoryAdapter;
import com.scrum.srumapp.epic.infrastructure.repository.EpicSpringDataRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EpicModuleConfig {

    // ---------- Repository Port Wiring ----------
    @Bean
    public EpicRepositoryPort epicRepositoryPort(
            EpicSpringDataRepository jpaRepo,
            com.scrum.srumapp.epic.infrastructure.mapper.EpicMapper mapper
    ) {
        return new EpicRepositoryAdapter(jpaRepo, mapper);
    }

    // ---------- USE CASES ----------
    @Bean
    public CreateEpicUseCase createEpicUseCase(EpicRepositoryPort repo) {
        return new CreateEpicUseCase(repo);
    }

    @Bean
    public GetEpicUseCase getEpicUseCase(EpicRepositoryPort repo) {
        return new GetEpicUseCase(repo);
    }

    @Bean
    public UpdateEpicUseCase updateEpicUseCase(EpicRepositoryPort repo) {
        return new UpdateEpicUseCase(repo);
    }

    @Bean
    public DeleteEpicUseCase deleteEpicUseCase(EpicRepositoryPort repo) {
        return new DeleteEpicUseCase(repo);
    }
}
