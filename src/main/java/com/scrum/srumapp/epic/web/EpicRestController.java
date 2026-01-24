package com.scrum.srumapp.epic.web;

import com.scrum.srumapp.epic.application.CreateEpicUseCase;
import com.scrum.srumapp.epic.application.DeleteEpicUseCase;
import com.scrum.srumapp.epic.application.GetEpicUseCase;
import com.scrum.srumapp.epic.application.UpdateEpicUseCase;
import com.scrum.srumapp.epic.domain.model.Epic;
import com.scrum.srumapp.epic.web.request.CreateEpicRequest;
import com.scrum.srumapp.epic.web.request.UpdateEpicRequest;
import com.scrum.srumapp.epic.web.response.CreateEpicResponse;
import com.scrum.srumapp.epic.web.response.EpicResponse;
import com.scrum.srumapp.epic.web.response.UpdateEpicResponse;
import com.scrum.srumapp.shared.web.response.ApiResponse;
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
@RequestMapping("/epics")
@Tag(name = "Epics", description = "Epic management endpoints. Epics represent large features that can be broken down into user stories.")
public class EpicRestController {

    private final CreateEpicUseCase createEpicUseCase;
    private final GetEpicUseCase getEpicUseCase;
    private final UpdateEpicUseCase updateEpicUseCase;
    private final DeleteEpicUseCase deleteEpicUseCase;

    public EpicRestController(
            CreateEpicUseCase createEpicUseCase,
            GetEpicUseCase getEpicUseCase,
            UpdateEpicUseCase updateEpicUseCase,
            DeleteEpicUseCase deleteEpicUseCase
    ) {
        this.createEpicUseCase = createEpicUseCase;
        this.getEpicUseCase = getEpicUseCase;
        this.updateEpicUseCase = updateEpicUseCase;
        this.deleteEpicUseCase = deleteEpicUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @Operation(summary = "Create a new epic", description = "Creates a new epic that can be linked to user stories.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Epic created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - PRODUCT_OWNER role required")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<CreateEpicResponse>> create(@Valid @RequestBody CreateEpicRequest request) {
        var input = new CreateEpicUseCase.Input(
                request.title(),
                request.description()
        );

        Epic created = createEpicUseCase.execute(input);

        CreateEpicResponse response = new CreateEpicResponse(
                created.getId(),
                created.getTitle(),
                created.getDescription()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Epic created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<UpdateEpicResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEpicRequest request
    ) {
        var input = new UpdateEpicUseCase.Input(
                id,
                request.title(),
                request.description()
        );

        Epic updated = updateEpicUseCase.execute(input);

        UpdateEpicResponse response = new UpdateEpicResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getDescription()
        );

        return ResponseEntity.ok(ApiResponse.success("Epic updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        deleteEpicUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.success("Epic deleted successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EpicResponse>>> getAll() {
        List<Epic> epics = getEpicUseCase.getAll();
        List<EpicResponse> responses = epics.stream()
                .map(epic -> new EpicResponse(
                        epic.getId(),
                        epic.getTitle(),
                        epic.getDescription()
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EpicResponse>> getById(@PathVariable Long id) {
        Epic epic = getEpicUseCase.getById(id);
        EpicResponse response = new EpicResponse(
                epic.getId(),
                epic.getTitle(),
                epic.getDescription()
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
