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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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

    private User mockUser;

    @BeforeEach
    void setUp() {
        Role role = Role.builder().name("ROLE_USER").build();
        mockUser = User.builder()
                .id(1L)
                .username("vunam")
                .password("encoded_password")
                .email("vunam@email.com")
                .roles(Set.of(role))
                .build();
    }

    @Test
    void login_Success() {
        LoginRequest request = LoginRequest.builder()
                .username("vunam")
                .password("123456")
                .build();

        when(userRepository.findByUsername("vunam")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("123456", "encoded_password")).thenReturn(true);
        when(jwtTokenProvider.generateToken(any(), any(), any())).thenReturn("mock_token");

        AuthResponse response = authUseCase.login(request);

        assertThat(response.getToken()).isEqualTo("mock_token");
        assertThat(response.getUsername()).isEqualTo("vunam");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
    }

    @Test
    void login_ThrowsUserNotFoundException_WhenUsernameNotExist() {
        LoginRequest request = LoginRequest.builder()
                .username("ghost")
                .password("123456")
                .build();

        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authUseCase.login(request))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void login_ThrowsDomainException_WhenPasswordWrong() {
        LoginRequest request = LoginRequest.builder()
                .username("vunam")
                .password("sai_mat_khau")
                .build();

        when(userRepository.findByUsername("vunam")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("sai_mat_khau", "encoded_password")).thenReturn(false);

        assertThatThrownBy(() -> authUseCase.login(request))
                .isInstanceOf(DomainException.class)
                .hasMessage("Mật khẩu không chính xác!");
    }

    @Test
    void register_ThrowsDomainException_WhenUsernameAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .username("vunam")
                .password("123456")
                .email("new@email.com")
                .fullName("Vu Nam")
                .build();

        when(userRepository.existsByUsername("vunam")).thenReturn(true);

        assertThatThrownBy(() -> authUseCase.register(request))
                .isInstanceOf(DomainException.class)
                .hasMessage("Tên đăng nhập đã tồn tại!");
    }

    @Test
    void register_ThrowsDomainException_WhenEmailAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .username("newuser")
                .password("123456")
                .email("vunam@email.com")
                .fullName("New User")
                .build();

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("vunam@email.com")).thenReturn(true);

        assertThatThrownBy(() -> authUseCase.register(request))
                .isInstanceOf(DomainException.class)
                .hasMessage("Email đã tồn tại!");
    }
}
