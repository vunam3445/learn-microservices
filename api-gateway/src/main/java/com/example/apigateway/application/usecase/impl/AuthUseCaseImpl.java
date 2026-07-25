package com.example.apigateway.application.usecase.impl;

import com.example.apigateway.application.dto.AuthResponse;
import com.example.apigateway.application.dto.LoginRequest;
import com.example.apigateway.application.dto.RegisterRequest;
import com.example.apigateway.application.mapper.UserMapper;
import com.example.apigateway.application.usecase.AuthUseCase;
import com.example.apigateway.domain.entity.Role;
import com.example.apigateway.domain.entity.User;
import com.example.apigateway.domain.exception.DomainException;
import com.example.apigateway.domain.exception.UserNotFoundException;
import com.example.apigateway.domain.repository.RoleRepository;
import com.example.apigateway.domain.repository.UserRepository;
import com.example.apigateway.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthUseCaseImpl implements AuthUseCase {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UserNotFoundException("Không tìm thấy người dùng với username: " + request.getUsername()));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new DomainException("Mật khẩu không chính xác!");
        }

        List<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), roles);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .build();
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DomainException("Tên đăng nhập đã tồn tại!");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DomainException("Email đã tồn tại!");
        }

        // Tự động tìm hoặc tạo ROLE_USER nếu chưa có trong DB
        Role defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(defaultRole)); // Gán Set<Role> vào user

        User savedUser = userRepository.save(user);

        // Chuyển đổi Set<Role> sang List<String> danh sách tên quyền để đưa vào JWT Token
        List<String> rolesNames = savedUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        String token = jwtTokenProvider.generateToken(savedUser.getId(), savedUser.getUsername(), rolesNames);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .build();
    }

    @Override
    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }
}
