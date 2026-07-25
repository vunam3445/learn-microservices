package com.example.apigateway.infrastructure.persistence.adapter;

import com.example.apigateway.domain.entity.Role;
import com.example.apigateway.domain.repository.RoleRepository;
import com.example.apigateway.infrastructure.persistence.jpa.SpringDataRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RoleRepositoryImpl implements RoleRepository {

    private final SpringDataRoleRepository springDataRoleRepository;

    @Override
    public Role save(Role role) {
        return springDataRoleRepository.save(role);
    }

    @Override
    public Optional<Role> findByName(String name) {
        return springDataRoleRepository.findByName(name);
    }
}
