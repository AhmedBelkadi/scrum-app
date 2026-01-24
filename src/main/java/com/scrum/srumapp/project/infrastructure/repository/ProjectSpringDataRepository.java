package com.scrum.srumapp.project.infrastructure.repository;

import com.scrum.srumapp.project.infrastructure.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectSpringDataRepository extends JpaRepository<ProjectEntity, Long> {
}
