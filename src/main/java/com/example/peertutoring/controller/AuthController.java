package com.example.peertutoring.controller;

import com.example.peertutoring.dto.AuthResponse;
import com.example.peertutoring.dto.LoginRequest;
import com.example.peertutoring.dto.RegisterRequest;
import com.example.peertutoring.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public endpoints (permitAll in SecurityConfig): registration and login.
 * Everything else in the API requires a Bearer JWT.
 *
 * Status codes: 400 validation, 401 bad credentials, 409 email already registered.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Register and log in")
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    @Operation(summary = "Create an account as TUTOR or LEARNER and receive a JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created"),
            @ApiResponse(responseCode = "400", description = "Invalid body"),
            @ApiResponse(responseCode = "409", description = "Email already registered")
    })
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(body));
    }

    @PostMapping("/login")
    @Operation(summary = "Log in and receive a JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated"),
            @ApiResponse(responseCode = "400", description = "Invalid body"),
            @ApiResponse(responseCode = "401", description = "Bad credentials")
    })
    public AuthResponse login(@Valid @RequestBody LoginRequest body) {
        return service.login(body);
    }
}
