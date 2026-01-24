package com.scrum.srumapp.productbacklog.infrastructure.repository;

import com.scrum.srumapp.productbacklog.infrastructure.entity.ProductBacklogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductBacklogSpringDataRepository extends JpaRepository<ProductBacklogEntity, Long> {
    List<ProductBacklogEntity> findByProject_Id(Long projectId);
}
