package com.example.apigateway.presentation.controller;

import com.example.apigateway.application.dto.AuthResponse;
import com.example.apigateway.application.usecase.AuthUseCase;
import com.example.apigateway.domain.exception.DomainException;
import com.example.apigateway.presentation.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthUseCase authUseCase;

    @InjectMocks
    private AuthController authController;

    private final AuthResponse mockResponse = AuthResponse.builder()
            .token("mock_token")
            .tokenType("Bearer")
            .userId(1L)
            .username("vunam")
            .build();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_Returns400_WhenPasswordIsBlank() throws Exception {
        String body = """
            { "username": "vunam", "password": " " }
            """;

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void login_Returns400_WhenUsernameIsBlank() throws Exception {
        String body = """
            { "username": "", "password": "123456" }
            """;

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.username").exists());
    }

    @Test
    void login_Returns200_WhenCredentialsValid() throws Exception {
        when(authUseCase.login(any())).thenReturn(mockResponse);

        String body = """
            { "username": "vunam", "password": "123456" }
            """;

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("mock_token"))
            .andExpect(jsonPath("$.username").value("vunam"));
    }

    @Test
    void register_Returns400_WhenEmailInvalid() throws Exception {
        String body = """
            {
              "username": "newuser",
              "password": "123456",
              "email": "khong-phai-email",
              "fullName": "Vu Nam"
            }
            """;

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void register_Returns400_WhenDomainExceptionThrown() throws Exception {
        when(authUseCase.register(any())).thenThrow(new DomainException("Tên đăng nhập đã tồn tại!"));

        String body = """
            {
              "username": "vunam",
              "password": "123456",
              "email": "valid@email.com",
              "fullName": "Vu Nam"
            }
            """;

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Tên đăng nhập đã tồn tại!"));
    }
}

