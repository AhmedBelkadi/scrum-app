package com.scrum.srumapp.task.web;

import com.scrum.srumapp.task.application.AssignTaskToDeveloperUseCase;
import com.scrum.srumapp.task.application.CreateTaskUseCase;
import com.scrum.srumapp.task.application.GetTaskUseCase;
import com.scrum.srumapp.task.application.UpdateTaskStatusUseCase;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.task.web.request.AssignTaskRequest;
import com.scrum.srumapp.task.web.request.CreateTaskRequest;
import com.scrum.srumapp.task.web.request.UpdateTaskStatusRequest;
import com.scrum.srumapp.task.web.response.CreateTaskResponse;
import com.scrum.srumapp.task.web.response.TaskResponse;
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
@RequestMapping("/tasks")
@Tag(name = "Tasks", description = "Task management endpoints. Tasks track work items within user stories.")
public class TaskRestController {

    private final CreateTaskUseCase createTaskUseCase;
    private final GetTaskUseCase getTaskUseCase;
    private final UpdateTaskStatusUseCase updateTaskStatusUseCase;
    private final AssignTaskToDeveloperUseCase assignTaskToDeveloperUseCase;

    public TaskRestController(
            CreateTaskUseCase createTaskUseCase,
            GetTaskUseCase getTaskUseCase,
            UpdateTaskStatusUseCase updateTaskStatusUseCase,
            AssignTaskToDeveloperUseCase assignTaskToDeveloperUseCase
    ) {
        this.createTaskUseCase = createTaskUseCase;
        this.getTaskUseCase = getTaskUseCase;
        this.updateTaskStatusUseCase = updateTaskStatusUseCase;
        this.assignTaskToDeveloperUseCase = assignTaskToDeveloperUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEVELOPER', 'SCRUM_MASTER')")
    @Operation(summary = "Create a new task", description = "Creates a new task associated with a user story. History tracking is automatically enabled.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Task created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<CreateTaskResponse>> create(@Valid @RequestBody CreateTaskRequest request) {
        var input = new CreateTaskUseCase.Input(
                request.userStoryId(),
                request.title(),
                request.description()
        );

        Task created = createTaskUseCase.execute(input);

        CreateTaskResponse response = new CreateTaskResponse(
                created.getId(),
                created.getTitle(),
                created.getDescription(),
                created.getStatus(),
                created.getUserStory() != null ? created.getUserStory().getId() : null,
                created.getAssignedTo() != null ? created.getAssignedTo().getId() : null
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created successfully", response));
    }

    @PutMapping("/{taskId}/status")
    @PreAuthorize("hasRole('DEVELOPER') and @projectSecurityService.isTaskProjectMember(#taskId)")
    @Operation(summary = "Update task status", description = "Updates the status of a task. Task must be assigned before status can be set to IN_PROGRESS. History is tracked.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task status updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - not a project member"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Conflict - task must be assigned before IN_PROGRESS")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        var input = new UpdateTaskStatusUseCase.Input(
                taskId,
                request.newStatus()
        );

        Task updated = updateTaskStatusUseCase.execute(input);

        TaskResponse response = new TaskResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getDescription(),
                updated.getStatus(),
                updated.getUserStory() != null ? updated.getUserStory().getId() : null,
                updated.getAssignedTo() != null ? updated.getAssignedTo().getId() : null
        );

        return ResponseEntity.ok(ApiResponse.success("Task status updated successfully", response));
    }

    @PutMapping("/{taskId}/assign")
    @PreAuthorize("hasRole('SCRUM_MASTER') and @projectSecurityService.isTaskProjectMember(#taskId)")
    @Operation(summary = "Assign task to developer", description = "Assigns a task to a developer. Only Scrum Master can assign tasks. History is tracked.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task assigned successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - not a project member"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Task or user not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<TaskResponse>> assignTask(
            @PathVariable Long taskId,
            @Valid @RequestBody AssignTaskRequest request
    ) {
        var input = new AssignTaskToDeveloperUseCase.Input(
                taskId,
                request.userId()
        );

        Task assigned = assignTaskToDeveloperUseCase.execute(input);

        TaskResponse response = new TaskResponse(
                assigned.getId(),
                assigned.getTitle(),
                assigned.getDescription(),
                assigned.getStatus(),
                assigned.getUserStory() != null ? assigned.getUserStory().getId() : null,
                assigned.getAssignedTo() != null ? assigned.getAssignedTo().getId() : null
        );

        return ResponseEntity.ok(ApiResponse.success("Task assigned successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAll() {
        List<Task> tasks = getTaskUseCase.getAll();
        List<TaskResponse> responses = tasks.stream()
                .map(task -> new TaskResponse(
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getStatus(),
                        task.getUserStory() != null ? task.getUserStory().getId() : null,
                        task.getAssignedTo() != null ? task.getAssignedTo().getId() : null
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(@PathVariable Long id) {
        Task task = getTaskUseCase.getById(id);
        TaskResponse response = new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserStory() != null ? task.getUserStory().getId() : null,
                task.getAssignedTo() != null ? task.getAssignedTo().getId() : null
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/user-story/{userStoryId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByUserStoryId(@PathVariable Long userStoryId) {
        List<Task> tasks = getTaskUseCase.getByUserStoryId(userStoryId);
        List<TaskResponse> responses = tasks.stream()
                .map(task -> new TaskResponse(
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getStatus(),
                        task.getUserStory() != null ? task.getUserStory().getId() : null,
                        task.getAssignedTo() != null ? task.getAssignedTo().getId() : null
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
