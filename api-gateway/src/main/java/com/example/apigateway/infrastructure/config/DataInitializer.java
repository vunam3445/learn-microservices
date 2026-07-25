package com.example.apigateway.infrastructure.config;

import com.example.apigateway.domain.entity.Role;
import com.example.apigateway.domain.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        createRoleIfNotFound("ROLE_USER");
        createRoleIfNotFound("ROLE_ADMIN");
    }

    private void createRoleIfNotFound(String roleName) {
        roleRepository.findByName(roleName).ifPresentOrElse(
            role -> log.info("Role [{}] đã tồn tại trong database.", roleName),
            () -> {
                Role newRole = roleRepository.save(Role.builder().name(roleName).build());
                log.info("Tạo mới thành công Role default: [{}]", newRole.getName());
            }
        );
    }
}
