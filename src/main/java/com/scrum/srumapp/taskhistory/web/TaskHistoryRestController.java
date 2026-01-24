package com.scrum.srumapp.taskhistory.web;

import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.taskhistory.application.GetTaskHistoryUseCase;
import com.scrum.srumapp.taskhistory.domain.model.TaskHistory;
import com.scrum.srumapp.taskhistory.web.response.TaskHistoryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks/{taskId}/history")
@Tag(name = "Task History", description = "Task history tracking endpoints. Retrieves audit logs for task changes.")
public class TaskHistoryRestController {

    private final GetTaskHistoryUseCase getTaskHistoryUseCase;

    public TaskHistoryRestController(GetTaskHistoryUseCase getTaskHistoryUseCase) {
        this.getTaskHistoryUseCase = getTaskHistoryUseCase;
    }

    @GetMapping
    @Operation(summary = "Get task history", description = "Retrieves the complete history of changes for a specific task, including status updates, assignments, and field changes.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Task history retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Task not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<List<TaskHistoryResponse>>> getHistory(@PathVariable Long taskId) {
        List<TaskHistory> history = getTaskHistoryUseCase.execute(taskId);
        List<TaskHistoryResponse> responses = history.stream()
                .map(h -> new TaskHistoryResponse(
                        h.getId(),
                        h.getTaskId(),
                        h.getAction(),
                        h.getFieldName(),
                        h.getOldValue(),
                        h.getNewValue(),
                        h.getChangedByUserId(),
                        h.getChangedAt()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
}
