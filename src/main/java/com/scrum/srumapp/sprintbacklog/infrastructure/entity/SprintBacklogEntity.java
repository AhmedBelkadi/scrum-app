package com.scrum.srumapp.sprintbacklog.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "sprint_backlogs")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SprintBacklogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "start_date", nullable = false)
    private Date startDate;
    
    @Column(name = "end_date", nullable = false)
    private Date endDate;
    
    @Column(nullable = false)
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private com.scrum.srumapp.project.infrastructure.entity.ProjectEntity project;
}
