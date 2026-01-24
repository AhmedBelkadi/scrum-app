package com.scrum.srumapp.shared.infrastructure.security;

import com.scrum.srumapp.projectmember.domain.ProjectMemberRepositoryPort;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import java.util.function.Supplier;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations;
import org.springframework.security.core.Authentication;

public class ProjectMethodSecurityExpressionHandler extends DefaultMethodSecurityExpressionHandler {

    private final ProjectMemberRepositoryPort projectMemberRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public ProjectMethodSecurityExpressionHandler(
            ProjectMemberRepositoryPort projectMemberRepositoryPort,
            UserRepositoryPort userRepositoryPort
    ) {
        this.projectMemberRepositoryPort = projectMemberRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @Override
    protected MethodSecurityExpressionOperations createSecurityExpressionRoot(
            Authentication authentication, MethodInvocation invocation) {
        // Use Supplier for lazy initialization (Spring Security 7.0+)
        Supplier<Authentication> authenticationSupplier = () -> authentication;
        
        ProjectSecurityExpressionRoot root = new ProjectSecurityExpressionRoot(
                authenticationSupplier,
                invocation,
                projectMemberRepositoryPort,
                userRepositoryPort
        );
        root.setPermissionEvaluator(getPermissionEvaluator());
        root.setFilterObject(invocation); // Set filter object to access method parameters
        return root;
    }
}
