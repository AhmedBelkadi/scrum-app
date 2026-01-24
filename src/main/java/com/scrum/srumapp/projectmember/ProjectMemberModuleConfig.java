package com.scrum.srumapp.projectmember;

import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.projectmember.application.AddProjectMemberUseCase;
import com.scrum.srumapp.projectmember.application.GetProjectMembersUseCase;
import com.scrum.srumapp.projectmember.application.RemoveProjectMemberUseCase;
import com.scrum.srumapp.projectmember.application.UpdateProjectMemberRoleUseCase;
import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.projectmember.infrastructure.mapper.ProjectMemberMapper;
import com.scrum.srumapp.projectmember.infrastructure.repository.ProjectMemberRepositoryAdapter;
import com.scrum.srumapp.projectmember.infrastructure.repository.ProjectMemberSpringDataRepository;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProjectMemberModuleConfig {

    @Bean
    public ProjectMemberRepositoryPort projectMemberRepositoryPort(
            ProjectMemberSpringDataRepository springDataRepository,
            ProjectMemberMapper mapper,
            UserRepositoryPort userRepositoryPort,
            ProjectRepositoryPort projectRepositoryPort,
            jakarta.persistence.EntityManager entityManager
    ) {
        return new ProjectMemberRepositoryAdapter(
                springDataRepository,
                mapper,
                userRepositoryPort,
                projectRepositoryPort,
                entityManager
        );
    }

    @Bean
    public AddProjectMemberUseCase addProjectMemberUseCase(
            ProjectMemberRepositoryPort projectMemberRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            ProjectRepositoryPort projectRepositoryPort
    ) {
        return new AddProjectMemberUseCase(
                projectMemberRepositoryPort,
                userRepositoryPort,
                projectRepositoryPort
        );
    }

    @Bean
    public RemoveProjectMemberUseCase removeProjectMemberUseCase(
            ProjectMemberRepositoryPort projectMemberRepositoryPort
    ) {
        return new RemoveProjectMemberUseCase(projectMemberRepositoryPort);
    }

    @Bean
    public GetProjectMembersUseCase getProjectMembersUseCase(
            ProjectMemberRepositoryPort projectMemberRepositoryPort
    ) {
        return new GetProjectMembersUseCase(projectMemberRepositoryPort);
    }

    @Bean
    public UpdateProjectMemberRoleUseCase updateProjectMemberRoleUseCase(
            ProjectMemberRepositoryPort projectMemberRepositoryPort
    ) {
        return new UpdateProjectMemberRoleUseCase(projectMemberRepositoryPort);
    }
}
