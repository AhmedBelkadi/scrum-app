package com.scrum.srumapp.userstory.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_stories")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserStoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    private String description;
    
    @Column(name = "story_points")
    private int storyPoints;
    
    private String status;
    
    @ElementCollection
    @CollectionTable(name = "user_story_acceptance_criteria", joinColumns = @JoinColumn(name = "user_story_id"))
    @Column(name = "criterion")
    private List<String> acceptanceCriteria = new ArrayList<>();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_backlog_id")
    private com.scrum.srumapp.productbacklog.infrastructure.entity.ProductBacklogEntity productBacklog;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "epic_id")
    private com.scrum.srumapp.epic.infrastructure.entity.EpicEntity epic;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_backlog_id")
    private com.scrum.srumapp.sprintbacklog.infrastructure.entity.SprintBacklogEntity sprintBacklog;
}