package com.example.peertutoring.service;

import com.example.peertutoring.dto.AuthResponse;
import com.example.peertutoring.dto.LoginRequest;
import com.example.peertutoring.dto.RegisterRequest;

public interface AuthService {

    /** Creates an account with a BCrypt-hashed password. 409 if the email is already registered. */
    AuthResponse register(RegisterRequest request);

    /** Verifies credentials and issues a JWT. 401 on bad credentials. */
    AuthResponse login(LoginRequest request);
}
