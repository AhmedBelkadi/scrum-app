package com.scrum.srumapp.project;

import com.scrum.srumapp.project.application.CreateProjectUseCase;
import com.scrum.srumapp.project.application.DeleteProjectUseCase;
import com.scrum.srumapp.project.application.GetProjectUseCase;
import com.scrum.srumapp.project.application.UpdateProjectUseCase;
import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.projectmember.application.AddProjectMemberUseCase;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.project.infrastructure.mapper.ProjectMapper;
import com.scrum.srumapp.project.infrastructure.repository.ProjectRepositoryAdapter;
import com.scrum.srumapp.project.infrastructure.repository.ProjectSpringDataRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProjectModuleConfig {

    @Bean
    public ProjectRepositoryPort projectRepositoryPort(
            ProjectSpringDataRepository springDataRepository,
            ProjectMapper mapper
    ) {
        return new ProjectRepositoryAdapter(springDataRepository, mapper);
    }

    @Bean
    public CreateProjectUseCase createProjectUseCase(
            ProjectRepositoryPort repo,
            AddProjectMemberUseCase addProjectMemberUseCase,
            UserRepositoryPort userRepositoryPort
    ) {
        return new CreateProjectUseCase(repo, addProjectMemberUseCase, userRepositoryPort);
    }

    @Bean
    public GetProjectUseCase getProjectUseCase(ProjectRepositoryPort repo) {
        return new GetProjectUseCase(repo);
    }

    @Bean
    public UpdateProjectUseCase updateProjectUseCase(ProjectRepositoryPort repo) {
        return new UpdateProjectUseCase(repo);
    }

    @Bean
    public DeleteProjectUseCase deleteProjectUseCase(ProjectRepositoryPort repo) {
        return new DeleteProjectUseCase(repo);
    }
}
