package com.scrum.srumapp.user.infrastructure.repository;

import com.scrum.srumapp.user.infrastructure.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSpringDataRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    
    boolean existsByEmail(String email);
}
