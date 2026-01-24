package com.scrum.srumapp.user.infrastructure.repository;

import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.infrastructure.entity.UserEntity;
import com.scrum.srumapp.user.infrastructure.mapper.UserMapper;

import java.util.Optional;

public class UserRepositoryAdapter implements UserRepositoryPort {
    private final UserSpringDataRepository userSpringDataRepository;
    private final UserMapper mapper;

    public UserRepositoryAdapter(
            UserSpringDataRepository userSpringDataRepository,
            UserMapper mapper
    ) {
        this.userSpringDataRepository = userSpringDataRepository;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        UserEntity saved = userSpringDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userSpringDataRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userSpringDataRepository.findByEmail(email)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userSpringDataRepository.existsByEmail(email);
    }
}
