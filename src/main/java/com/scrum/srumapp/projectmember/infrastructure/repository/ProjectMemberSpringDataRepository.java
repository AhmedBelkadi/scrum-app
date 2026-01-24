package com.scrum.srumapp.projectmember.infrastructure.repository;

import com.scrum.srumapp.projectmember.infrastructure.entity.ProjectMemberEntity;
import com.scrum.srumapp.user.domain.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberSpringDataRepository extends JpaRepository<ProjectMemberEntity, Long> {
    Optional<ProjectMemberEntity> findByUser_IdAndProject_Id(Long userId, Long projectId);
    
    List<ProjectMemberEntity> findByUser_Id(Long userId);
    
    List<ProjectMemberEntity> findByProject_Id(Long projectId);
    
    List<ProjectMemberEntity> findByProject_IdAndRole(Long projectId, UserRole role);
    
    boolean existsByUser_IdAndProject_Id(Long userId, Long projectId);
    
    void deleteByUser_IdAndProject_Id(Long userId, Long projectId);
}
