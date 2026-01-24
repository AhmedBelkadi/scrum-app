package com.scrum.srumapp.epic.infrastructure.repository;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.epic.domain.model.Epic;
import com.scrum.srumapp.epic.infrastructure.entity.EpicEntity;
import com.scrum.srumapp.epic.infrastructure.mapper.EpicMapper;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EpicRepositoryAdapter implements EpicRepositoryPort {
    private final EpicSpringDataRepository epicSpringDataRepository;
    private final EpicMapper mapper;

    public EpicRepositoryAdapter(
            EpicSpringDataRepository epicSpringDataRepository,
            EpicMapper mapper
    ) {
        this.epicSpringDataRepository = epicSpringDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Epic save(Epic epic) {
        EpicEntity entity = mapper.toEntity(epic);
        EpicEntity saved = epicSpringDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Epic> findById(Long id) {
        return epicSpringDataRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Epic> findAll() {
        return epicSpringDataRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(Long id) {
        epicSpringDataRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return epicSpringDataRepository.existsById(id);
    }
}
