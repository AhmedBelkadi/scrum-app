package com.scrum.srumapp.productbacklog.application;

import com.scrum.srumapp.productbacklog.domain.ProductBacklogRepositoryPort;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.project.domain.ProjectRepositoryPort;
import com.scrum.srumapp.project.domain.model.Project;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public class CreateProductBackLogUseCase {
    private final ProductBacklogRepositoryPort productBacklogRepositoryPort;
    private final ProjectRepositoryPort projectRepositoryPort;

    public CreateProductBackLogUseCase(
            ProductBacklogRepositoryPort productBacklogRepositoryPort,
            ProjectRepositoryPort projectRepositoryPort
    ) {
        this.productBacklogRepositoryPort = Objects.requireNonNull(productBacklogRepositoryPort);
        this.projectRepositoryPort = Objects.requireNonNull(projectRepositoryPort);
    }

    @Transactional
    public ProductBacklog execute(Input input) {
        ProductBacklog productBacklog = new ProductBacklog(input.name);
        
        if (input.projectId != null) {
            Project project = projectRepositoryPort.findById(input.projectId)
                    .orElseThrow(() -> new NoSuchElementException("Project not found with id: " + input.projectId));
            
            // Validate: Only one product backlog per project
            List<ProductBacklog> existingBacklogs = productBacklogRepositoryPort.findByProjectId(input.projectId);
            if (!existingBacklogs.isEmpty()) {
                throw new IllegalStateException("Project already has a product backlog. Only one product backlog per project is allowed.");
            }
            
            productBacklog.setProject(project);
        }
        
        return productBacklogRepositoryPort.save(productBacklog);
    }

    public static record Input(String name, Long projectId) {}
}
