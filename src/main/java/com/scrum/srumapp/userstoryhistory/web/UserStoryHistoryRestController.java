package com.scrum.srumapp.userstoryhistory.web;

import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.userstoryhistory.application.GetUserStoryHistoryUseCase;
import com.scrum.srumapp.userstoryhistory.domain.model.UserStoryHistory;
import com.scrum.srumapp.userstoryhistory.web.response.UserStoryHistoryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user-stories/{userStoryId}/history")
@Tag(name = "User Story History", description = "User story history tracking endpoints. Retrieves audit logs for user story changes.")
public class UserStoryHistoryRestController {

    private final GetUserStoryHistoryUseCase getUserStoryHistoryUseCase;

    public UserStoryHistoryRestController(GetUserStoryHistoryUseCase getUserStoryHistoryUseCase) {
        this.getUserStoryHistoryUseCase = getUserStoryHistoryUseCase;
    }

    @GetMapping
    @Operation(summary = "Get user story history", description = "Retrieves the complete history of changes for a specific user story, including updates, status changes, and sprint movements.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User story history retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User story not found")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<List<UserStoryHistoryResponse>>> getHistory(@PathVariable Long userStoryId) {
        List<UserStoryHistory> history = getUserStoryHistoryUseCase.execute(userStoryId);
        List<UserStoryHistoryResponse> responses = history.stream()
                .map(h -> new UserStoryHistoryResponse(
                        h.getId(),
                        h.getUserStoryId(),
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
