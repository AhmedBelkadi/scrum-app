package com.scrum.srumapp.productbacklog;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.productbacklog.application.AddUserStoryToProductBacklogUseCase;
import com.scrum.srumapp.productbacklog.application.CreateProductBackLogUseCase;
import com.scrum.srumapp.productbacklog.application.GetProductBacklogUseCase;
import com.scrum.srumapp.productbacklog.application.LinkEpicToUserStoryUseCase;
import com.scrum.srumapp.productbacklog.application.PrioritizeUserStoryUseCase;
import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.service.PrioritizationService;
import com.scrum.srumapp.productbacklog.infrastructure.repository.ProductBacklogRepositoryAdapter;
import com.scrum.srumapp.productbacklog.infrastructure.repository.ProductBacklogSpringDataRepository;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

@Configuration
public class ProductBacklogModuleConfig {

    // ---------- Repository Port Wiring ----------
    @Bean
    public ProductBacklogRepositoryPort productBacklogRepositoryPort(
            ProductBacklogSpringDataRepository jpaRepo,
            com.scrum.srumapp.productbacklog.infrastructure.mapper.ProductBacklogMapper mapper,
            com.scrum.srumapp.project.domain.ProjectRepositoryPort projectRepositoryPort,
            @Lazy com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort userStoryRepositoryPort,
            jakarta.persistence.EntityManager entityManager
    ) {
        return new ProductBacklogRepositoryAdapter(jpaRepo, mapper, projectRepositoryPort, userStoryRepositoryPort, entityManager);
    }

    // ---------- Domain Services ----------
    @Bean
    public PrioritizationService prioritizationService() {
        return new PrioritizationService();
    }

    // ---------- USE CASES ----------
    @Bean
    public CreateProductBackLogUseCase createProductBackLogUseCase(
            ProductBacklogRepositoryPort repo,
            com.scrum.srumapp.project.domain.ProjectRepositoryPort projectRepo
    ) {
        return new CreateProductBackLogUseCase(repo, projectRepo);
    }

    @Bean
    public GetProductBacklogUseCase getProductBacklogUseCase(
            ProductBacklogRepositoryPort repo
    ) {
        return new GetProductBacklogUseCase(repo);
    }

    @Bean
    public AddUserStoryToProductBacklogUseCase addUserStoryToProductBacklogUseCase(
            ProductBacklogRepositoryPort productBacklogRepo,
            UserStoryRepositoryPort userStoryRepo
    ) {
        return new AddUserStoryToProductBacklogUseCase(productBacklogRepo, userStoryRepo);
    }

    @Bean
    public PrioritizeUserStoryUseCase prioritizeUserStoryUseCase(
            ProductBacklogRepositoryPort productBacklogRepo,
            PrioritizationService prioritizationService
    ) {
        return new PrioritizeUserStoryUseCase(productBacklogRepo, prioritizationService);
    }

    @Bean
    public LinkEpicToUserStoryUseCase linkEpicToUserStoryUseCase(
            ProductBacklogRepositoryPort productBacklogRepo,
            EpicRepositoryPort epicRepo,
            com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort userStoryRepo
    ) {
        return new LinkEpicToUserStoryUseCase(productBacklogRepo, epicRepo, userStoryRepo);
    }
}
