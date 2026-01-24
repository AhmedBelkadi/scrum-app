package com.scrum.srumapp.sprintbacklog.web;

import com.scrum.srumapp.sprintbacklog.application.AddUserStoryToSprintUseCase;
import com.scrum.srumapp.sprintbacklog.application.CloseSprintUseCase;
import com.scrum.srumapp.sprintbacklog.application.CreateSprintBackLogUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetSprintBacklogUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetSprintBurndownUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetSprintHistoryUseCase;
import com.scrum.srumapp.sprintbacklog.application.GetTeamVelocityMetricsUseCase;
import com.scrum.srumapp.sprintbacklog.application.StartSprintUseCase;
import com.scrum.srumapp.sprintbacklog.application.TrackSprintProgressUseCase;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.sprintbacklog.web.request.AddUserStoryToSprintRequest;
import com.scrum.srumapp.sprintbacklog.web.request.CreateSprintBacklogRequest;
import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.sprintbacklog.web.response.BurndownChartResponse;
import com.scrum.srumapp.sprintbacklog.web.response.CreateSprintBacklogResponse;
import com.scrum.srumapp.sprintbacklog.web.response.SprintBacklogResponse;
import com.scrum.srumapp.sprintbacklog.web.response.SprintHistoryResponse;
import com.scrum.srumapp.sprintbacklog.web.response.SprintProgressResponse;
import com.scrum.srumapp.sprintbacklog.web.response.VelocityMetricsResponse;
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
@RequestMapping("/sprint-backlogs")
@Tag(name = "Sprint Backlogs", description = "Sprint management endpoints. Includes burndown charts, velocity metrics, and sprint history.")
public class SprintBacklogRestController {

    private final CreateSprintBackLogUseCase createSprintBackLogUseCase;
    private final GetSprintBacklogUseCase getSprintBacklogUseCase;
    private final StartSprintUseCase startSprintUseCase;
    private final CloseSprintUseCase closeSprintUseCase;
    private final AddUserStoryToSprintUseCase addUserStoryToSprintUseCase;
    private final TrackSprintProgressUseCase trackSprintProgressUseCase;
    private final GetSprintBurndownUseCase getSprintBurndownUseCase;
    private final GetSprintHistoryUseCase getSprintHistoryUseCase;
    private final GetTeamVelocityMetricsUseCase getTeamVelocityMetricsUseCase;

    public SprintBacklogRestController(
            CreateSprintBackLogUseCase createSprintBackLogUseCase,
            GetSprintBacklogUseCase getSprintBacklogUseCase,
            StartSprintUseCase startSprintUseCase,
            CloseSprintUseCase closeSprintUseCase,
            AddUserStoryToSprintUseCase addUserStoryToSprintUseCase,
            TrackSprintProgressUseCase trackSprintProgressUseCase,
            GetSprintBurndownUseCase getSprintBurndownUseCase,
            GetSprintHistoryUseCase getSprintHistoryUseCase,
            GetTeamVelocityMetricsUseCase getTeamVelocityMetricsUseCase
    ) {
        this.createSprintBackLogUseCase = createSprintBackLogUseCase;
        this.getSprintBacklogUseCase = getSprintBacklogUseCase;
        this.startSprintUseCase = startSprintUseCase;
        this.closeSprintUseCase = closeSprintUseCase;
        this.addUserStoryToSprintUseCase = addUserStoryToSprintUseCase;
        this.trackSprintProgressUseCase = trackSprintProgressUseCase;
        this.getSprintBurndownUseCase = getSprintBurndownUseCase;
        this.getSprintHistoryUseCase = getSprintHistoryUseCase;
        this.getTeamVelocityMetricsUseCase = getTeamVelocityMetricsUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCRUM_MASTER', 'PRODUCT_OWNER')")
    @Operation(summary = "Create a new sprint", description = "Creates a new sprint backlog for a project.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Sprint created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<CreateSprintBacklogResponse>> create(@Valid @RequestBody CreateSprintBacklogRequest request) {
        var input = new CreateSprintBackLogUseCase.Input(
                request.name(),
                request.startDate(),
                request.endDate(),
                request.projectId()
        );

        SprintBacklog created = createSprintBackLogUseCase.execute(input);

        CreateSprintBacklogResponse response = new CreateSprintBacklogResponse(
                created.getId(),
                created.getName(),
                created.getStartDate(),
                created.getEndDate(),
                created.getStatus(),
                created.getProject() != null ? created.getProject().getId() : null
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Sprint backlog created successfully", response));
    }

    @PostMapping("/{sprintId}/start")
    @PreAuthorize("hasRole('SCRUM_MASTER')")
    public ResponseEntity<ApiResponse<SprintBacklogResponse>> startSprint(@PathVariable Long sprintId) {
        SprintBacklog started = startSprintUseCase.execute(sprintId);

        SprintBacklogResponse response = new SprintBacklogResponse(
                started.getId(),
                started.getName(),
                started.getStartDate(),
                started.getEndDate(),
                started.getStatus(),
                started.getProject() != null ? started.getProject().getId() : null
        );

        return ResponseEntity.ok(ApiResponse.success("Sprint started successfully", response));
    }

    @PostMapping("/{sprintId}/close")
    @PreAuthorize("hasRole('SCRUM_MASTER')")
    public ResponseEntity<ApiResponse<SprintBacklogResponse>> closeSprint(@PathVariable Long sprintId) {
        SprintBacklog closed = closeSprintUseCase.execute(sprintId);

        SprintBacklogResponse response = new SprintBacklogResponse(
                closed.getId(),
                closed.getName(),
                closed.getStartDate(),
                closed.getEndDate(),
                closed.getStatus(),
                closed.getProject() != null ? closed.getProject().getId() : null
        );

        return ResponseEntity.ok(ApiResponse.success("Sprint closed successfully", response));
    }

    @PostMapping("/{sprintId}/user-stories")
    @PreAuthorize("hasRole('SCRUM_MASTER')")
    public ResponseEntity<ApiResponse<SprintBacklogResponse>> addUserStory(
            @PathVariable Long sprintId,
            @Valid @RequestBody AddUserStoryToSprintRequest request
    ) {
        var input = new AddUserStoryToSprintUseCase.Input(
                sprintId,
                request.title(),
                request.description(),
                request.priority()
        );

        SprintBacklog updated = addUserStoryToSprintUseCase.execute(input);

        SprintBacklogResponse response = new SprintBacklogResponse(
                updated.getId(),
                updated.getName(),
                updated.getStartDate(),
                updated.getEndDate(),
                updated.getStatus(),
                updated.getProject() != null ? updated.getProject().getId() : null
        );

        return ResponseEntity.ok(ApiResponse.success("User story added to sprint successfully", response));
    }

    @GetMapping("/{sprintId}/progress")
    public ResponseEntity<ApiResponse<SprintProgressResponse>> trackProgress(@PathVariable Long sprintId) {
        var progressReport = trackSprintProgressUseCase.execute(sprintId);

        SprintProgressResponse response = new SprintProgressResponse(
                progressReport.sprintId(),
                progressReport.sprintName(),
                progressReport.status(),
                progressReport.totalUserStories(),
                progressReport.doneUserStories(),
                progressReport.inProgressUserStories(),
                progressReport.toDoUserStories(),
                progressReport.taskStatusCount()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{sprintId}/burndown")
    @Operation(summary = "Get burndown chart", description = "Retrieves the burndown chart data for a sprint, showing task completion progress over time.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Burndown chart retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Sprint not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<BurndownChartResponse>> getBurndownChart(@PathVariable Long sprintId) {
        var burndownReport = getSprintBurndownUseCase.execute(sprintId);

        BurndownChartResponse response = new BurndownChartResponse(
                burndownReport.sprintId(),
                burndownReport.sprintName(),
                burndownReport.status(),
                burndownReport.startDate(),
                burndownReport.endDate(),
                burndownReport.currentDate(),
                burndownReport.totalTasks(),
                burndownReport.remainingTasks(),
                burndownReport.completedTasks(),
                burndownReport.inProgressTasks(),
                burndownReport.toDoTasks(),
                burndownReport.totalDays(),
                burndownReport.daysElapsed(),
                burndownReport.daysRemaining(),
                burndownReport.idealRemainingTasks(),
                burndownReport.completionPercentage(),
                burndownReport.idealCompletionPercentage()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/history")
    @Operation(summary = "Get sprint history", description = "Retrieves the history of completed sprints. Optionally filter by projectId.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sprint history retrieved successfully")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<List<SprintHistoryResponse>>> getSprintHistory(
            @RequestParam(required = false) Long projectId
    ) {
        List<GetSprintHistoryUseCase.SprintHistoryItem> historyItems = getSprintHistoryUseCase.execute(projectId);
        
        List<SprintHistoryResponse> responses = historyItems.stream()
                .map(item -> new SprintHistoryResponse(
                        item.sprintId(),
                        item.sprintName(),
                        item.startDate(),
                        item.endDate(),
                        item.durationDays(),
                        item.totalUserStories(),
                        item.completedUserStories(),
                        item.totalStoryPoints(),
                        item.completedStoryPoints(),
                        item.totalTasks(),
                        item.completedTasks(),
                        item.velocity(),
                        item.velocityInStoryPoints(),
                        item.projectId()
                ))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/velocity")
    @Operation(summary = "Get team velocity metrics", description = "Retrieves team velocity metrics including average, min, max, and standard deviation. Optionally filter by projectId.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Velocity metrics retrieved successfully")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<VelocityMetricsResponse>> getTeamVelocityMetrics(
            @RequestParam(required = false) Long projectId
    ) {
        var metrics = getTeamVelocityMetricsUseCase.execute(projectId);
        
        VelocityMetricsResponse response = new VelocityMetricsResponse(
                metrics.projectId(),
                metrics.totalSprints(),
                metrics.averageVelocity(),
                metrics.minVelocity(),
                metrics.maxVelocity(),
                metrics.minVelocityInStoryPoints(),
                metrics.maxVelocityInStoryPoints(),
                metrics.averageVelocityInStoryPoints(),
                metrics.standardDeviation(),
                metrics.standardDeviationInStoryPoints(),
                metrics.lastSprintVelocity(),
                metrics.lastSprintVelocityInStoryPoints()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SprintBacklogResponse>>> getAll() {
        List<SprintBacklog> sprintBacklogs = getSprintBacklogUseCase.getAll();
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

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SprintBacklogResponse>> getById(@PathVariable Long id) {
        SprintBacklog sprintBacklog = getSprintBacklogUseCase.getById(id);
        SprintBacklogResponse response = new SprintBacklogResponse(
                sprintBacklog.getId(),
                sprintBacklog.getName(),
                sprintBacklog.getStartDate(),
                sprintBacklog.getEndDate(),
                sprintBacklog.getStatus(),
                sprintBacklog.getProject() != null ? sprintBacklog.getProject().getId() : null
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
