package com.scrum.srumapp.projectmember.domain;

import com.scrum.srumapp.projectmember.domain.model.ProjectMember;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepositoryPort {
    ProjectMember save(ProjectMember projectMember);
    
    Optional<ProjectMember> findById(Long id);
    
    Optional<ProjectMember> findByUserIdAndProjectId(Long userId, Long projectId);
    
    List<ProjectMember> findByUserId(Long userId);
    
    List<ProjectMember> findByProjectId(Long projectId);
    
    List<ProjectMember> findByProjectIdAndRole(Long projectId, com.scrum.srumapp.user.domain.model.UserRole role);
    
    boolean existsByUserIdAndProjectId(Long userId, Long projectId);
    
    void deleteById(Long id);
    
    void deleteByUserIdAndProjectId(Long userId, Long projectId);
}
