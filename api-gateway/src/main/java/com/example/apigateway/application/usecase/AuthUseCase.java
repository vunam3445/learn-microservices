package com.example.apigateway.application.usecase;

import com.example.apigateway.application.dto.AuthResponse;
import com.example.apigateway.application.dto.LoginRequest;
import com.example.apigateway.application.dto.RegisterRequest;

public interface AuthUseCase {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
    boolean validateToken(String token);
}
