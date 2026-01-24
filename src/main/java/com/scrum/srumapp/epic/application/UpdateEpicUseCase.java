package com.scrum.srumapp.epic.application;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.epic.domain.model.Epic;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

public class UpdateEpicUseCase {
    private final EpicRepositoryPort epicRepositoryPort;

    public UpdateEpicUseCase(EpicRepositoryPort epicRepositoryPort) {
        this.epicRepositoryPort = epicRepositoryPort;
    }

    @Transactional
    public Epic execute(Input input) {
        Epic epic = epicRepositoryPort.findById(input.id)
                .orElseThrow(() -> new NoSuchElementException("Epic not found with id: " + input.id));

        if (input.title != null) {
            epic.setTitle(input.title);
        }
        if (input.description != null) {
            epic.setDescription(input.description);
        }

        return epicRepositoryPort.save(epic);
    }

    public static record Input(
            Long id,
            String title,
            String description
    ) {}
}
