package com.company.eems.config;

import com.company.eems.entity.Role;
import com.company.eems.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create default roles if they don't exist
        createRoleIfNotExists("ADMIN", "System administrator with full access");
        createRoleIfNotExists("EMPLOYEE", "Regular employee who submits expenses");
        createRoleIfNotExists("MANAGER", "Manager who approves/rejects expenses");
        createRoleIfNotExists("FINANCE", "Finance team member who processes payments");
    }

    private void createRoleIfNotExists(String roleName, String description) {
        if (!roleRepository.existsByRoleName(roleName)) {
            Role role = new Role();
            role.setRoleName(roleName);
            role.setDescription(description);
            role.setCreatedAt(LocalDateTime.now());
            role.setUpdatedAt(LocalDateTime.now());
            roleRepository.save(role);
            System.out.println("Created role: " + roleName);
        }
    }
}