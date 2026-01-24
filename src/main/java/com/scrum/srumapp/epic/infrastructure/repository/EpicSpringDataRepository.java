package com.scrum.srumapp.epic.infrastructure.repository;

import com.scrum.srumapp.epic.infrastructure.entity.EpicEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EpicSpringDataRepository extends JpaRepository<EpicEntity, Long> {
}
