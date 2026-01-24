package com.scrum.srumapp.projectmember.infrastructure.entity;

import com.scrum.srumapp.user.domain.model.UserRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "project_members", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "project_id"})
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProjectMemberEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private com.scrum.srumapp.user.infrastructure.entity.UserEntity user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private com.scrum.srumapp.project.infrastructure.entity.ProjectEntity project;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;
    
    @Column(name = "joined_at", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date joinedAt;
}
