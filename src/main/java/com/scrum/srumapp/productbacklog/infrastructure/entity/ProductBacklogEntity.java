package com.scrum.srumapp.productbacklog.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "product_backlogs")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductBacklogEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private com.scrum.srumapp.project.infrastructure.entity.ProjectEntity project;
}
