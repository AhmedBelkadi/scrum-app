package com.scrum.srumapp.user.application;

import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.user.domain.model.UserRole;
import com.scrum.srumapp.user.domain.service.PasswordEncoder;
import com.scrum.srumapp.user.infrastructure.service.JwtService;

public class LoginUserUseCase {
    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginUserUseCase(
            UserRepositoryPort userRepositoryPort,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepositoryPort = userRepositoryPort;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResult execute(Input input) {
        User user = userRepositoryPort.findByEmail(input.email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(input.password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole());

        return new LoginResult(
                token,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole()
        );
    }

    public static record Input(
            String email,
            String password
    ) {}

    public static record LoginResult(
            String token,
            Long userId,
            String email,
            String firstName,
            String lastName,
            UserRole role
    ) {}
}
