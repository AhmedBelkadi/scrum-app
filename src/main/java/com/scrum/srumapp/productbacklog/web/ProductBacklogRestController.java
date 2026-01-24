package com.scrum.srumapp.productbacklog.web;

import com.scrum.srumapp.productbacklog.application.AddUserStoryToProductBacklogUseCase;
import com.scrum.srumapp.productbacklog.application.CreateProductBackLogUseCase;
import com.scrum.srumapp.productbacklog.application.GetProductBacklogUseCase;
import com.scrum.srumapp.productbacklog.application.LinkEpicToUserStoryUseCase;
import com.scrum.srumapp.productbacklog.application.PrioritizeUserStoryUseCase;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.productbacklog.web.request.AddUserStoryToProductBacklogRequest;
import com.scrum.srumapp.productbacklog.web.request.CreateProductBacklogRequest;
import com.scrum.srumapp.productbacklog.web.request.LinkEpicToUserStoryRequest;
import com.scrum.srumapp.productbacklog.web.request.PrioritizeUserStoryRequest;
import com.scrum.srumapp.productbacklog.web.response.CreateProductBacklogResponse;
import com.scrum.srumapp.productbacklog.web.response.ProductBacklogResponse;
import com.scrum.srumapp.productbacklog.web.response.UserStoryLinkedResponse;
import com.scrum.srumapp.productbacklog.web.response.UserStoryPrioritizedResponse;
import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.userstory.domain.model.UserStory;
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
@RequestMapping("/product-backlogs")
@Tag(name = "Product Backlogs", description = "Product backlog management endpoints. Manages the collection of user stories for a project.")
public class ProductBacklogRestController {

    private final CreateProductBackLogUseCase createProductBackLogUseCase;
    private final GetProductBacklogUseCase getProductBacklogUseCase;
    private final AddUserStoryToProductBacklogUseCase addUserStoryToProductBacklogUseCase;
    private final PrioritizeUserStoryUseCase prioritizeUserStoryUseCase;
    private final LinkEpicToUserStoryUseCase linkEpicToUserStoryUseCase;

    public ProductBacklogRestController(
            CreateProductBackLogUseCase createProductBackLogUseCase,
            GetProductBacklogUseCase getProductBacklogUseCase,
            AddUserStoryToProductBacklogUseCase addUserStoryToProductBacklogUseCase,
            PrioritizeUserStoryUseCase prioritizeUserStoryUseCase,
            LinkEpicToUserStoryUseCase linkEpicToUserStoryUseCase
    ) {
        this.createProductBackLogUseCase = createProductBackLogUseCase;
        this.getProductBacklogUseCase = getProductBacklogUseCase;
        this.addUserStoryToProductBacklogUseCase = addUserStoryToProductBacklogUseCase;
        this.prioritizeUserStoryUseCase = prioritizeUserStoryUseCase;
        this.linkEpicToUserStoryUseCase = linkEpicToUserStoryUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    @Operation(summary = "Create a new product backlog", description = "Creates a new product backlog for a project.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Product backlog created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied - PRODUCT_OWNER role required")
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ApiResponse<CreateProductBacklogResponse>> create(@Valid @RequestBody CreateProductBacklogRequest request) {
        var input = new CreateProductBackLogUseCase.Input(request.name(), request.projectId());
        ProductBacklog created = createProductBackLogUseCase.execute(input);

        CreateProductBacklogResponse response = new CreateProductBacklogResponse(
                created.getId(),
                created.getName(),
                created.getProject() != null ? created.getProject().getId() : null
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product backlog created successfully", response));
    }

    @PostMapping("/{productBacklogId}/user-stories")
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<ProductBacklogResponse>> addUserStory(
            @PathVariable Long productBacklogId,
            @Valid @RequestBody AddUserStoryToProductBacklogRequest request
    ) {
        var input = new AddUserStoryToProductBacklogUseCase.Input(
                productBacklogId,
                request.userStoryId()
        );

        ProductBacklog updated = addUserStoryToProductBacklogUseCase.execute(input);

        ProductBacklogResponse response = new ProductBacklogResponse(
                updated.getId(),
                updated.getName(),
                updated.getProject() != null ? updated.getProject().getId() : null
        );

        return ResponseEntity.ok(ApiResponse.success("User story added to product backlog", response));
    }

    @PutMapping("/{productBacklogId}/user-stories/{userStoryId}/prioritize")
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<UserStoryPrioritizedResponse>> prioritizeUserStory(
            @PathVariable Long productBacklogId,
            @PathVariable Long userStoryId,
            @Valid @RequestBody PrioritizeUserStoryRequest request
    ) {
        var input = new PrioritizeUserStoryUseCase.Input(
                productBacklogId,
                userStoryId,
                request.businessValue(),
                request.effort(),
                request.urgency(),
                request.risk(),
                request.hasDependencies(),
                request.moSCoW()
        );

        UserStory updated = prioritizeUserStoryUseCase.execute(input);

        UserStoryPrioritizedResponse response = new UserStoryPrioritizedResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getDescription(),
                updated.getPriority(),
                updated.getStatus(),
                updated.getAcceptanceCriteria()
        );

        return ResponseEntity.ok(ApiResponse.success("User story prioritized successfully", response));
    }

    @PostMapping("/{productBacklogId}/user-stories/{userStoryId}/link-epic")
    @PreAuthorize("hasRole('PRODUCT_OWNER')")
    public ResponseEntity<ApiResponse<UserStoryLinkedResponse>> linkEpicToUserStory(
            @PathVariable Long productBacklogId,
            @PathVariable Long userStoryId,
            @Valid @RequestBody LinkEpicToUserStoryRequest request
    ) {
        var input = new LinkEpicToUserStoryUseCase.Input(
                productBacklogId,
                userStoryId, // Use path variable instead of request
                request.epicId()
        );

        UserStory updated = linkEpicToUserStoryUseCase.execute(input);

        UserStoryLinkedResponse response = new UserStoryLinkedResponse(
                updated.getId(),
                updated.getTitle(),
                updated.getDescription(),
                updated.getPriority(),
                updated.getStatus(),
                updated.getAcceptanceCriteria(),
                updated.getEpic() != null ? updated.getEpic().getId() : null
        );

        return ResponseEntity.ok(ApiResponse.success("Epic linked to user story successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductBacklogResponse>>> getAll() {
        List<ProductBacklog> productBacklogs = getProductBacklogUseCase.getAll();
        List<ProductBacklogResponse> responses = productBacklogs.stream()
                .map(pb -> new ProductBacklogResponse(
                        pb.getId(),
                        pb.getName(),
                        pb.getProject() != null ? pb.getProject().getId() : null
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(responses));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductBacklogResponse>> getById(@PathVariable Long id) {
        ProductBacklog productBacklog = getProductBacklogUseCase.getById(id);
        ProductBacklogResponse response = new ProductBacklogResponse(
                productBacklog.getId(),
                productBacklog.getName(),
                productBacklog.getProject() != null ? productBacklog.getProject().getId() : null
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
