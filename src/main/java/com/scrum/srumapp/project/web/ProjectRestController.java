package com.scrum.srumapp.project.web;

import com.scrum.srumapp.productbacklog.application.GetProductBacklogUseCase;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.productbacklog.web.response.ProductBacklogResponse;
import com.scrum.srumapp.project.application.CreateProjectUseCase;
import com.scrum.srumapp.project.application.DeleteProjectUseCase;
import com.scrum.srumapp.project.application.GetProjectUseCase;
import com.scrum.srumapp.project.application.UpdateProjectUseCase;
import com.scrum.srumapp.project.domain.model.Project;
import com.scrum.srumapp.project.web.request.CreateProjectRequest;
import com.scrum.srumapp.project.web.request.UpdateProjectRequest;
import com.scrum.srumapp.project.web.response.CreateProjectResponse;
import com.scrum.srumapp.project.web.response.ProjectResponse;
import com.scrum.srumapp.shared.domain.service.CurrentUserService;
import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.sprintbacklog.application.GetSprintBacklogUseCase;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.sprintbacklog.web.response.SprintBacklogResponse;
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
@RequestMapping("/projects")
@Tag(name = "Projects", description = "Project management endpoints. Project creators are automatically added as members.")
public class ProjectRestController {

    private final CreateProjectUseCase createProjectUseCase;
    private final GetProjectUseCase getProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final GetProductBacklogUseCase getProductBacklogUseCase;
    private final GetSprintBacklogUseCase getSprintBacklogUseCase;

    public ProjectRestController(
            CreateProjectUseCase createProjectUseCase,
            GetProjectUseCase getProjectUseCase,
            UpdateProjectUseCase updateProjectUseCase,
            DeleteProjectUseCase deleteProjectUseCase,
            GetProductBacklogUseCase getProductBacklogUseCase,
            GetSprintBacklogUseCase getSprintBacklogUseCase
    ) {
        this.createProjectUseCase = createProjectUseCase;
        this.getProjectUseCase = getProjectUseCase;
        this.updateProjectUseCase = updateProjectUseCase;
        this.deleteProjectUseCase = deleteProjectUseCase;
        this.getProductBacklogUseCase = getProductBacklogUseCase;
        this.getSprintBacklogUseCase = getSprintBacklogUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @Operation(summary = "Create a new project", description = "Creates a new project. The creator is automatically added as a PRODUCT_OWNER member.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Project created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - PRODUCT_OWNER role required")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<CreateProjectResponse>> create(@Valid @RequestBody CreateProjectRequest request) {
        String creatorEmail = CurrentUserService.getCurrentUserEmail()
                .orElse(null); // Auto-inscription: get current user email
        
        var input = new CreateProjectUseCase.Input(
                request.name(),
                request.description(),
                request.startDate(),
                request.endDate(),
                request.sprintDurationDays(),
                creatorEmail
        );

        Project created = createProjectUseCase.execute(input);

        CreateProjectResponse response = new CreateProjectResponse(
                created.getId(),
                created.getName(),
                created.getDescription(),
                created.getStartDate(),
                created.getEndDate(),
                created.getStatus(),
                created.getSprintDurationDays()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Project created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all projects", description = "Retrieves a list of all projects. No authentication required.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Projects retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getAll() {
        List<ProjectResponse> projects = getProjectUseCase.getAll().stream()
                .map(p -> new ProjectResponse(
                        p.getId(),
                        p.getName(),
                        p.getDescription(),
                        p.getStartDate(),
                        p.getEndDate(),
                        p.getStatus(),
                        p.getSprintDurationDays()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(projects));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@projectSecurityService.isProjectMember(#id)")
    @Operation(summary = "Get project by ID", description = "Retrieves a project by its ID. Requires project membership.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Project retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - not a project member"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Project not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<ProjectResponse>> getById(@PathVariable Long id) {
        Project project = getProjectUseCase.getById(id);
        ProjectResponse response = new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStartDate(),
                project.getEndDate(),
                project.getStatus(),
                project.getSprintDurationDays()
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@projectSecurityService.hasProjectRole(#id, T(com.scrum.srumapp.user.domain.model.UserRole).PRODUCT_OWNER)")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProjectRequest request
    ) {
        var input = new UpdateProjectUseCase.Input(
                id,
                request.name(),
                request.description(),
                request.startDate(),
                request.endDate(),
                request.status(),
                request.sprintDurationDays()
        );
        Project updated = updateProjectUseCase.execute(input);
        ProjectResponse response = new ProjectResponse(
                updated.getId(),
                updated.getName(),
                updated.getDescription(),
                updated.getStartDate(),
                updated.getEndDate(),
                updated.getStatus(),
                updated.getSprintDurationDays()
        );
        return ResponseEntity.ok(ApiResponse.success("Project updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@projectSecurityService.hasProjectRole(#id, T(com.scrum.srumapp.user.domain.model.UserRole).PRODUCT_OWNER)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        deleteProjectUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.success("Project deleted successfully"));
    }

    @GetMapping("/{projectId}/product-backlogs")
    public ResponseEntity<ApiResponse<List<ProductBacklogResponse>>> getProductBacklogs(@PathVariable Long projectId) {
        // Verify project exists
        getProjectUseCase.getById(projectId);

        List<ProductBacklog> productBacklogs = getProductBacklogUseCase.getByProjectId(projectId);
        List<ProductBacklogResponse> responses = productBacklogs.stream()
                .map(pb -> new ProductBacklogResponse(
                        pb.getId(),
                        pb.getName(),
                        pb.getProject() != null ? pb.getProject().getId() : null
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{projectId}/sprints")
    public ResponseEntity<ApiResponse<List<SprintBacklogResponse>>> getSprints(@PathVariable Long projectId) {
        // Verify project exists
        getProjectUseCase.getById(projectId);

        List<SprintBacklog> sprintBacklogs = getSprintBacklogUseCase.getByProjectId(projectId);
        List<SprintBacklogResponse> responses = sprintBacklogs.stream()
                .map(sb -> new SprintBacklogResponse(
                        sb.getId(),
                        sb.getName(),
                        sb.getStartDate(),
                        sb.getEndDate(),
                        sb.getStatus(),
                        sb.getProject() != null ? sb.getProject().getId() : null
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
