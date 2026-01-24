package com.scrum.srumapp.projectmember.web;

import com.scrum.srumapp.projectmember.application.AddProjectMemberUseCase;
import com.scrum.srumapp.projectmember.application.GetProjectMembersUseCase;
import com.scrum.srumapp.projectmember.application.RemoveProjectMemberUseCase;
import com.scrum.srumapp.projectmember.application.UpdateProjectMemberRoleUseCase;
import com.scrum.srumapp.projectmember.domain.model.ProjectMember;
import com.scrum.srumapp.projectmember.web.request.AddProjectMemberRequest;
import com.scrum.srumapp.projectmember.web.request.UpdateProjectMemberRoleRequest;
import com.scrum.srumapp.projectmember.web.response.ProjectMemberResponse;
import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.user.domain.model.UserRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/project-members")
@Tag(name = "Project Members", description = "Project membership management endpoints. Manages user roles within projects.")
public class ProjectMemberRestController {

    private final AddProjectMemberUseCase addProjectMemberUseCase;
    private final RemoveProjectMemberUseCase removeProjectMemberUseCase;
    private final GetProjectMembersUseCase getProjectMembersUseCase;
    private final UpdateProjectMemberRoleUseCase updateProjectMemberRoleUseCase;

    public ProjectMemberRestController(
            AddProjectMemberUseCase addProjectMemberUseCase,
            RemoveProjectMemberUseCase removeProjectMemberUseCase,
            GetProjectMembersUseCase getProjectMembersUseCase,
            UpdateProjectMemberRoleUseCase updateProjectMemberRoleUseCase
    ) {
        this.addProjectMemberUseCase = addProjectMemberUseCase;
        this.removeProjectMemberUseCase = removeProjectMemberUseCase;
        this.getProjectMembersUseCase = getProjectMembersUseCase;
        this.updateProjectMemberRoleUseCase = updateProjectMemberRoleUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCRUM_MASTER', 'PRODUCT_OWNER')")
    @Operation(summary = "Add a member to a project", description = "Adds a user as a member to a project with a specific role.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Member added successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<ProjectMemberResponse>> addMember(@Valid @RequestBody AddProjectMemberRequest request) {
        var input = new AddProjectMemberUseCase.Input(
                request.userId(),
                request.projectId(),
                request.role()
        );

        ProjectMember added = addProjectMemberUseCase.execute(input);

        ProjectMemberResponse response = new ProjectMemberResponse(
                added.getId(),
                added.getUser().getId(),
                added.getUser().getEmail(),
                added.getUser().getFirstName() + " " + added.getUser().getLastName(),
                added.getProject().getId(),
                added.getProject().getName(),
                added.getRole(),
                added.getJoinedAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Project member added successfully", response));
    }

    @DeleteMapping("/users/{userId}/projects/{projectId}")
    @PreAuthorize("hasAnyRole('SCRUM_MASTER', 'PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable Long userId,
            @PathVariable Long projectId
    ) {
        var input = new RemoveProjectMemberUseCase.Input(userId, projectId);
        removeProjectMemberUseCase.execute(input);
        return ResponseEntity.ok(ApiResponse.success("Project member removed successfully"));
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<ApiResponse<List<ProjectMemberResponse>>> getMembersByProject(@PathVariable Long projectId) {
        List<ProjectMember> members = getProjectMembersUseCase.getByProjectId(projectId);
        List<ProjectMemberResponse> responses = members.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/projects/{projectId}/role/{role}")
    public ResponseEntity<ApiResponse<List<ProjectMemberResponse>>> getMembersByProjectAndRole(
            @PathVariable Long projectId,
            @PathVariable UserRole role
    ) {
        List<ProjectMember> members = getProjectMembersUseCase.getByProjectIdAndRole(projectId, role);
        List<ProjectMemberResponse> responses = members.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<List<ProjectMemberResponse>>> getProjectsByUser(@PathVariable Long userId) {
        List<ProjectMember> members = getProjectMembersUseCase.getByUserId(userId);
        List<ProjectMemberResponse> responses = members.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @PutMapping("/users/{userId}/projects/{projectId}/role")
    @PreAuthorize("hasAnyRole('SCRUM_MASTER', 'PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<ProjectMemberResponse>> updateRole(
            @PathVariable Long userId,
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectMemberRoleRequest request
    ) {
        var input = new UpdateProjectMemberRoleUseCase.Input(userId, projectId, request.newRole());
        ProjectMember updated = updateProjectMemberRoleUseCase.execute(input);

        ProjectMemberResponse response = toResponse(updated);
        return ResponseEntity.ok(ApiResponse.success("Project member role updated successfully", response));
    }

    private ProjectMemberResponse toResponse(ProjectMember member) {
        String fullName = (member.getUser().getFirstName() != null ? member.getUser().getFirstName() : "") +
                " " + (member.getUser().getLastName() != null ? member.getUser().getLastName() : "");
        fullName = fullName.trim();
        if (fullName.isEmpty()) {
            fullName = member.getUser().getEmail(); // Fallback to email if name is empty
        }
        
        return new ProjectMemberResponse(
                member.getId(),
                member.getUser().getId(),
                member.getUser().getEmail(),
                fullName,
                member.getProject().getId(),
                member.getProject().getName(),
                member.getRole(),
                member.getJoinedAt()
        );
    }
}
