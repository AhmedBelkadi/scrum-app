package com.scrum.srumapp.userstory.web;

import com.scrum.srumapp.userstory.application.CreateUserStoryUseCase;
import com.scrum.srumapp.userstory.application.DeleteUserStoryUseCase;
import com.scrum.srumapp.userstory.application.GetUserStoryUseCase;
import com.scrum.srumapp.userstory.application.MoveUserStoryToSprintUseCase;
import com.scrum.srumapp.userstory.application.UpdateUserStoryUseCase;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import com.scrum.srumapp.userstory.web.request.CreateUserStoryRequest;
import com.scrum.srumapp.userstory.web.request.MoveUserStoryToSprintRequest;
import com.scrum.srumapp.userstory.web.request.UpdateUserStoryRequest;
import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.userstory.web.response.CreateUserStoryResponse;
import com.scrum.srumapp.userstory.web.response.UserStoryResponse;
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
@RequestMapping("/user-stories")
@Tag(name = "User Stories", description = "User story management endpoints. History tracking is enabled for all updates.")
public class UserStoryRestController {

    private final CreateUserStoryUseCase createUserStoryUseCase;
    private final GetUserStoryUseCase getUserStoryUseCase;
    private final UpdateUserStoryUseCase updateUserStoryUseCase;
    private final DeleteUserStoryUseCase deleteUserStoryUseCase;
    private final MoveUserStoryToSprintUseCase moveUserStoryToSprintUseCase;

    public UserStoryRestController(
            CreateUserStoryUseCase createUserStoryUseCase,
            GetUserStoryUseCase getUserStoryUseCase,
            UpdateUserStoryUseCase updateUserStoryUseCase,
            DeleteUserStoryUseCase deleteUserStoryUseCase,
            MoveUserStoryToSprintUseCase moveUserStoryToSprintUseCase
    ) {
        this.createUserStoryUseCase = createUserStoryUseCase;
        this.getUserStoryUseCase = getUserStoryUseCase;
        this.updateUserStoryUseCase = updateUserStoryUseCase;
        this.deleteUserStoryUseCase = deleteUserStoryUseCase;
        this.moveUserStoryToSprintUseCase = moveUserStoryToSprintUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @Operation(summary = "Create a new user story", description = "Creates a new user story. History tracking is automatically enabled.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User story created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - PRODUCT_OWNER role required")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<CreateUserStoryResponse>> create(@Valid @RequestBody CreateUserStoryRequest request) {
        var input = new CreateUserStoryUseCase.Input(
                request.title(),
                request.description(),
                request.storyPoints(),
                request.acceptanceCriteria()
        );

        UserStory created = createUserStoryUseCase.execute(input);

        CreateUserStoryResponse response = new CreateUserStoryResponse(
                created.getId(),
                created.getTitle(),
                created.getDescription(),
                created.getPriority(),
                created.getStatus(),
                created.getAcceptanceCriteria()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User story created successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserStoryResponse>>> getAll() {
        List<UserStory> userStories = getUserStoryUseCase.getAll();
        List<UserStoryResponse> responses = userStories.stream()
                .map(us -> new UserStoryResponse(
                        us.getId(),
                        us.getTitle(),
                        us.getDescription(),
                        us.getPriority(),
                        us.getStatus(),
                        us.getAcceptanceCriteria()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserStoryResponse>> getById(@PathVariable Long id) {
        UserStory userStory = getUserStoryUseCase.getById(id);
        UserStoryResponse response = new UserStoryResponse(
                userStory.getId(),
                userStory.getTitle(),
                userStory.getDescription(),
                userStory.getPriority(),
                userStory.getStatus(),
                userStory.getAcceptanceCriteria()
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<UserStoryResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStoryRequest request
    ) {
        var input = new UpdateUserStoryUseCase.Input(
                id,
                request.title(),
                request.description(),
                request.priority(),
                request.acceptanceCriteria()
        );

        UserStory updated = updateUserStoryUseCase.execute(input);

        UserStoryResponse response = new UserStoryResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getDescription(),
                updated.getPriority(),
                updated.getStatus(),
                updated.getAcceptanceCriteria()
        );

        return ResponseEntity.ok(ApiResponse.success("User story updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        deleteUserStoryUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.success("User story deleted successfully"));
    }

    @PutMapping("/{id}/move-to-sprint")
    @PreAuthorize("hasAnyRole('SCRUM_MASTER', 'PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<UserStoryResponse>> moveToSprint(
            @PathVariable Long id,
            @Valid @RequestBody MoveUserStoryToSprintRequest request
    ) {
        var input = new MoveUserStoryToSprintUseCase.Input(id, request.targetSprintId());
        UserStory moved = moveUserStoryToSprintUseCase.execute(input);

        UserStoryResponse response = new UserStoryResponse(
                moved.getId(),
                moved.getTitle(),
                moved.getDescription(),
                moved.getPriority(),
                moved.getStatus(),
                moved.getAcceptanceCriteria()
        );

        return ResponseEntity.ok(ApiResponse.success("User story moved successfully", response));
    }
}
