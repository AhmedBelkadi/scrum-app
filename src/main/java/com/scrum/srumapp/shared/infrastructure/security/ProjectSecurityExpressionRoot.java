package com.scrum.srumapp.shared.infrastructure.security;

import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.projectmember.domain.model.ProjectMember;
import com.scrum.srumapp.shared.domain.service.CurrentUserService;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.domain.model.UserRole;
import org.springframework.security.access.expression.SecurityExpressionRoot;
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations;
import org.springframework.security.core.Authentication;

import java.util.Optional;
import java.util.function.Supplier;

public class ProjectSecurityExpressionRoot extends SecurityExpressionRoot implements MethodSecurityExpressionOperations {

    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private Object filterObject;
    private Object returnObject;

    public ProjectSecurityExpressionRoot(
            Supplier<Authentication> authenticationSupplier,
            Object object,
            ProjectMemberRepositoryPort projectMemberRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        super(authenticationSupplier, object);
        this.projectMemberRepositoryPort = projectMemberRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    public boolean isProjectMember(Long projectId) {
        return getCurrentUser()
                .map(user -> projectMemberRepositoryPort.existsByUserIdAndProjectId(user.getId(), projectId))
                .orElse(false);
    }

    public boolean hasProjectRole(Long projectId, UserRole role) {
        return getCurrentUser()
                .map(user -> {
                    Optional<ProjectMember> member = projectMemberRepositoryPort.findByUserIdAndProjectId(user.getId(), projectId);
                    return member.isPresent() && member.get().hasRole(role);
                })
                .orElse(false);
    }

    public boolean hasAnyProjectRole(Long projectId, UserRole... roles) {
        return getCurrentUser()
                .map(user -> {
                    Optional<ProjectMember> member = projectMemberRepositoryPort.findByUserIdAndProjectId(user.getId(), projectId);
                    if (member.isEmpty()) {
                        return false;
                    }
                    for (UserRole role : roles) {
                        if (member.get().hasRole(role)) {
                            return true;
                        }
                    }
                    return false;
                })
                .orElse(false);
    }

    private Optional<User> getCurrentUser() {
        return CurrentUserService.getCurrentUserEmail()
                .flatMap(userRepositoryPort::findByEmail);
    }

    @Override
    public void setFilterObject(Object filterObject) {
        this.filterObject = filterObject;
    }

    @Override
    public Object getFilterObject() {
        return filterObject;
    }

    @Override
    public void setReturnObject(Object returnObject) {
        this.returnObject = returnObject;
    }

    @Override
    public Object getReturnObject() {
        return returnObject;
    }

    @Override
    public Object getThis() {
        return this;
    }
}
