package com.zorvyn.assessment.config;

import com.zorvyn.assessment.entity.Role;
import com.zorvyn.assessment.enums.RoleName;
import com.zorvyn.assessment.repository.RoleRepository;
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
    public void run(String... args) {
        for (RoleName roleName : RoleName.values()) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = Role.builder().name(roleName).build();
                roleRepository.save(role);
                log.info("Initialized role: {}", roleName);
            }
        }
        log.info("Role initialization complete.");
    }
}
