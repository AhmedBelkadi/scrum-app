package com.scrum.srumapp.shared.infrastructure.security;

import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.shared.domain.service.CurrentUserService;
import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import org.springframework.stereotype.Service;

@Service("projectSecurityService")
public class ProjectSecurityService {
    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final TaskRepositoryPort taskRepositoryPort;
    private final ProductBacklogRepositoryPort productBacklogRepositoryPort;

    public ProjectSecurityService(
            ProjectMemberRepositoryPort projectMemberRepositoryPort,
            UserRepositoryPort userRepositoryPort,
            TaskRepositoryPort taskRepositoryPort,
            ProductBacklogRepositoryPort productBacklogRepositoryPort
    ) {
        this.projectMemberRepositoryPort = projectMemberRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.taskRepositoryPort = taskRepositoryPort;
        this.productBacklogRepositoryPort = productBacklogRepositoryPort;
    }

    public boolean isProjectMember(Long projectId) {
        return CurrentUserService.getCurrentUserEmail()
                .flatMap(userRepositoryPort::findByEmail)
                .map(user -> projectMemberRepositoryPort.existsByUserIdAndProjectId(user.getId(), projectId))
                .orElse(false);
    }

    public boolean hasProjectRole(Long projectId, com.scrum.srumapp.user.domain.model.UserRole role) {
        return CurrentUserService.getCurrentUserEmail()
                .flatMap(userRepositoryPort::findByEmail)
                .map(user -> {
                    var member = projectMemberRepositoryPort.findByUserIdAndProjectId(user.getId(), projectId);
                    return member.isPresent() && member.get().hasRole(role);
                })
                .orElse(false);
    }

    public boolean isTaskProjectMember(Long taskId) {
        try {
            return taskRepositoryPort.findById(taskId)
                    .map(task -> {
                        if (task.getUserStory() == null || task.getUserStory().getId() == null) {
                            return false;
                        }
                        
                        // Find projectId directly using optimized query
                        Long userStoryId = task.getUserStory().getId();
                        Long projectId = productBacklogRepositoryPort.findProjectIdByUserStoryId(userStoryId)
                                .orElse(null);
                        
                        if (projectId == null) {
                            return false;
                        }
                        
                        return isProjectMember(projectId);
                    })
                    .orElse(false);
        } catch (Exception e) {
            // Log error and return false for security
            return false;
        }
    }
}
