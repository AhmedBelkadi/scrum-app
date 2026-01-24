package com.scrum.srumapp.user.web;

import com.scrum.srumapp.user.application.LoginUserUseCase;
import com.scrum.srumapp.user.application.RegisterUserUseCase;
import com.scrum.srumapp.user.domain.model.User;
import com.scrum.srumapp.shared.web.response.ApiResponse;
import com.scrum.srumapp.user.web.request.LoginRequest;
import com.scrum.srumapp.user.web.request.RegisterRequest;
import com.scrum.srumapp.user.web.response.LoginResponse;
import com.scrum.srumapp.user.web.response.RegisterResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "User registration and authentication endpoints")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;

    public AuthController(
            RegisterUserUseCase registerUserUseCase,
            LoginUserUseCase loginUserUseCase
    ) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account. No authentication required.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User registered successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input or user already exists")
    })
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        var input = new RegisterUserUseCase.Input(
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName(),
                request.role()
        );

        User registered = registerUserUseCase.execute(input);

        RegisterResponse response = new RegisterResponse(
                registered.getId(),
                registered.getEmail(),
                registered.getFirstName(),
                registered.getLastName(),
                registered.getRole()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates a user and returns a JWT token. No authentication required.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        var input = new LoginUserUseCase.Input(
                request.email(),
                request.password()
        );

        var result = loginUserUseCase.execute(input);

        LoginResponse response = new LoginResponse(
                result.token(),
                result.userId(),
                result.email(),
                result.firstName(),
                result.lastName(),
                result.role()
        );

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}
