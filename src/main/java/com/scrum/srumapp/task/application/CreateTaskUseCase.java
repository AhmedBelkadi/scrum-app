package com.scrum.srumapp.task.application;

import com.scrum.srumapp.task.domain.TaskRepositoryPort;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.userstory.domain.UserStoryRepositoryPort;
import com.scrum.srumapp.userstory.domain.model.UserStory;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class CreateTaskUseCase {
    private final TaskRepositoryPort taskRepositoryPort;
    private final UserStoryRepositoryPort userStoryRepositoryPort;

    public CreateTaskUseCase(
            TaskRepositoryPort taskRepositoryPort,
            UserStoryRepositoryPort userStoryRepositoryPort
    ) {
        this.taskRepositoryPort = taskRepositoryPort;
        this.userStoryRepositoryPort = userStoryRepositoryPort;
    }

    @Transactional
    public Task execute(Input input) {
        // Validate input
        if (input.userStoryId == null) {
            throw new IllegalArgumentException("UserStory ID cannot be null");
        }
        
        if (input.title == null || input.title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        
        // Retrieve UserStory
        UserStory userStory = userStoryRepositoryPort.findById(input.userStoryId)
                .orElseThrow(() -> new NoSuchElementException("UserStory not found with id: " + input.userStoryId));
        
        // Create and save task
        Task task = new Task(input.title, input.description, userStory);
        return taskRepositoryPort.save(task);
    }

    public static record Input(
            Long userStoryId,
            String title,
            String description
    ) {}
}
