package com.scrum.srumapp.epic.application;

import com.scrum.srumapp.epic.domain.EpicRepositoryPort;
import com.scrum.srumapp.epic.domain.model.Epic;
import org.springframework.transaction.annotation.Transactional;

public class CreateEpicUseCase {
    private final EpicRepositoryPort epicRepositoryPort;

    public CreateEpicUseCase(EpicRepositoryPort epicRepositoryPort) {
        this.epicRepositoryPort = epicRepositoryPort;
    }

    @Transactional
    public Epic execute(Input input) {
        Epic newEpic = new Epic(
                input.title,
                input.description
        );

        return epicRepositoryPort.save(newEpic);
    }

    public static record Input(
            String title,
            String description
    ) {}
}
