package com.scrum.srumapp.userstory.domain.model;

import com.scrum.srumapp.epic.domain.model.Epic;
import com.scrum.srumapp.productbacklog.domain.model.ProductBacklog;
import com.scrum.srumapp.sprintbacklog.domain.model.SprintBacklog;
import com.scrum.srumapp.task.domain.model.Task;
import com.scrum.srumapp.task.domain.model.TaskStatus;

import java.util.ArrayList;
import java.util.List;

public class UserStory {
    private Long id;

    // No-arg constructor for MapStruct and JPA
    public UserStory() {
        this.status = "TO_DO"; // Default status
        this.acceptanceCriteria = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    public UserStory(String title, String description, int priority) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = "TO_DO"; // Default status
        this.acceptanceCriteria = new ArrayList<>();
        this.tasks = new ArrayList<>();
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setEpic(Epic epic) {
        this.epic = epic;
    }

    public void setProductBacklog(ProductBacklog productBacklog) {
        this.productBacklog = productBacklog;
    }

    public void setSprintBacklog(SprintBacklog sprintBacklog) {
        this.sprintBacklog = sprintBacklog;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks != null ? tasks : new ArrayList<>();
    }

    public void setAcceptanceCriteria(List<String> acceptanceCriteria) {
        this.acceptanceCriteria = acceptanceCriteria != null ? acceptanceCriteria : new ArrayList<>();
    }

    private String title;
    private String description;
    private int priority;
    private List<String> acceptanceCriteria;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public Epic getEpic() {
        return epic;
    }

    public ProductBacklog getProductBacklog() {
        return productBacklog;
    }

    public SprintBacklog getSprintBacklog() {
        return sprintBacklog;
    }

    public List<Task> getTasks() {
        return tasks != null ? new ArrayList<>(tasks) : new ArrayList<>();
    }

    public List<String> getAcceptanceCriteria() {
        return acceptanceCriteria != null ? new ArrayList<>(acceptanceCriteria) : new ArrayList<>();
    }

    public void addAcceptanceCriterion(String criterion) {
        if (criterion == null || criterion.trim().isEmpty()) {
            throw new IllegalArgumentException("Acceptance criterion cannot be null or empty");
        }
        if (this.acceptanceCriteria == null) {
            this.acceptanceCriteria = new ArrayList<>();
        }
        if (!this.acceptanceCriteria.contains(criterion)) {
            this.acceptanceCriteria.add(criterion);
        }
    }

    public void removeAcceptanceCriterion(String criterion) {
        if (this.acceptanceCriteria != null && criterion != null) {
            this.acceptanceCriteria.remove(criterion);
        }
    }

    private String status;
    private Epic epic;
    private ProductBacklog productBacklog;
    private SprintBacklog sprintBacklog;

    private List<Task> tasks;

    public boolean isAllTasksDone() {
        if (tasks == null || tasks.isEmpty()) {
            return false; // No tasks means not done
        }
        for (Task task : tasks) {
            if (task.getStatus() == null || !task.getStatus().equals(TaskStatus.DONE)) {
                return false;
            }
        }
        return true;
    }

    public void markAsDone() {
        if( !isAllTasksDone() ){
            throw new IllegalStateException("Cannot mark user Story as DONE unless all tasks are DONE.");
        }
        this.status = "DONE";
    }
    public void markAsInProgress() {
        if (this.status != null && this.status.equals("DONE")) {
            throw new IllegalStateException("Cannot mark user Story as IN_PROGRESS if it is already DONE.");
        }
        this.status = "IN_PROGRESS";
    }
}
