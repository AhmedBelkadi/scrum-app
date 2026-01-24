package com.scrum.srumapp.user.application;

import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.domain.model.UserRole;
import com.scrum.srumapp.user.domain.service.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

public class RegisterUserUseCase {
    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserUseCase(
            UserRepositoryPort userRepositoryPort,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepositoryPort = userRepositoryPort;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User execute(Input input) {
        if (userRepositoryPort.existsByEmail(input.email)) {
            throw new IllegalArgumentException("User with email " + input.email + " already exists");
        }

        String encodedPassword = passwordEncoder.encode(input.password);

        User newUser = new User(
                input.email,
                encodedPassword,
                input.firstName,
                input.lastName,
                input.role
        );

        return userRepositoryPort.save(newUser);
    }

    public static record Input(
            String email,
            String password,
            String firstName,
            String lastName,
            UserRole role
    ) {}
}
