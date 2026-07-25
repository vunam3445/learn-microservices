package com.example.apigateway.domain.repository;

import com.example.apigateway.domain.entity.Role;

import java.util.Optional;

public interface RoleRepository {
    Role save(Role role);
    Optional<Role> findByName(String name);
}
