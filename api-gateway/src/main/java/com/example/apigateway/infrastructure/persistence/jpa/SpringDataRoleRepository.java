package com.example.apigateway.infrastructure.persistence.jpa;

import com.example.apigateway.domain.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpringDataRoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(String name);
}
