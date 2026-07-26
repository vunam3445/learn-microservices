package com.example.apigateway.application.usecase.impl;

import com.example.apigateway.application.dto.AuthResponse;
import com.example.apigateway.application.dto.LoginRequest;
import com.example.apigateway.application.dto.RegisterRequest;
import com.example.apigateway.application.mapper.UserMapper;
import com.example.apigateway.domain.entity.Role;
import com.example.apigateway.domain.entity.User;
import com.example.apigateway.domain.exception.DomainException;
import com.example.apigateway.domain.exception.UserNotFoundException;
import com.example.apigateway.domain.repository.RoleRepository;
import com.example.apigateway.domain.repository.UserRepository;
import com.example.apigateway.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthUseCaseImpl authUseCase;

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest("vunam", "123456");
        Role role = Role.builder().id(1).name("ROLE_USER").build();
        User user = User.builder().id(1L).username("vunam").password("encodedPass").roles(Set.of(role)).build();

        when(userRepository.findByUsername("vunam")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "encodedPass")).thenReturn(true);
        when(jwtTokenProvider.generateToken(any(), any(), any())).thenReturn("mock_token");

        AuthResponse response = authUseCase.login(request);

        assertNotNull(response);
        assertEquals("mock_token", response.getToken());
        assertEquals("vunam", response.getUsername());
    }

    @Test
    void login_UserNotFound_ThrowsException() {
        LoginRequest request = new LoginRequest("unknown", "123456");
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authUseCase.login(request));
    }

    @Test
    void login_WrongPassword_ThrowsException() {
        LoginRequest request = new LoginRequest("vunam", "wrong");
        User user = User.builder().id(1L).username("vunam").password("encodedPass").roles(Set.of()).build();

        when(userRepository.findByUsername("vunam")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encodedPass")).thenReturn(false);

        assertThrows(DomainException.class, () -> authUseCase.login(request));
    }

    @Test
    void register_Success() {
        RegisterRequest request = new RegisterRequest("newuser", "123456", "new@test.com", "New User");
        Role role = Role.builder().id(1).name("ROLE_USER").build();
        User user = User.builder().id(2L).username("newuser").password("123456").email("new@test.com").roles(Set.of(role)).build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role));
        when(userMapper.toEntity(request)).thenReturn(user);
        when(passwordEncoder.encode("123456")).thenReturn("encoded");
        when(userRepository.save(any())).thenReturn(user);
        when(jwtTokenProvider.generateToken(any(), any(), any())).thenReturn("mock_token");

        AuthResponse response = authUseCase.register(request);

        assertNotNull(response);
        assertEquals("mock_token", response.getToken());
    }

    @Test
    void register_RoleNotFound_ThrowsDomainException() {
        RegisterRequest request = new RegisterRequest("newuser", "123456", "new@test.com", "New User");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.empty());

        DomainException exception = assertThrows(DomainException.class, () -> authUseCase.register(request));
        assertTrue(exception.getMessage().contains("ROLE_USER"));
    }
}
