package com.scrum.srumapp.epic.application;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class DeleteEpicUseCase {
    private final EpicRepositoryPort epicRepositoryPort;

    public DeleteEpicUseCase(EpicRepositoryPort epicRepositoryPort) {
        this.epicRepositoryPort = epicRepositoryPort;
    }

    @Transactional
    public void execute(Long id) {
        if (!epicRepositoryPort.existsById(id)) {
            throw new NoSuchElementException("Epic not found with id: " + id);
        }
        epicRepositoryPort.deleteById(id);
    }
}
