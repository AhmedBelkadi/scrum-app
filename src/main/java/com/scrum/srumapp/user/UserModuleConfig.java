package com.scrum.srumapp.user;

import com.scrum.srumapp.user.application.LoginUserUseCase;
import com.scrum.srumapp.user.application.RegisterUserUseCase;
import com.scrum.srumapp.user.domain.UserRepositoryPort;
import com.scrum.srumapp.user.domain.service.PasswordEncoder;
import com.scrum.srumapp.user.infrastructure.repository.UserRepositoryAdapter;
import com.scrum.srumapp.user.infrastructure.repository.UserSpringDataRepository;
import com.scrum.srumapp.user.infrastructure.service.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserModuleConfig {

    // ---------- Repository Port Wiring ----------
    @Bean
    public UserRepositoryPort userRepositoryPort(
            UserSpringDataRepository jpaRepo,
            com.scrum.srumapp.user.infrastructure.mapper.UserMapper mapper
    ) {
        return new UserRepositoryAdapter(jpaRepo, mapper);
    }

    // ---------- USE CASES ----------
    @Bean
    public RegisterUserUseCase registerUserUseCase(
            UserRepositoryPort userRepo,
            PasswordEncoder passwordEncoder
    ) {
        return new RegisterUserUseCase(userRepo, passwordEncoder);
    }

    @Bean
    public LoginUserUseCase loginUserUseCase(
            UserRepositoryPort userRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        return new LoginUserUseCase(userRepo, passwordEncoder, jwtService);
    }
}
