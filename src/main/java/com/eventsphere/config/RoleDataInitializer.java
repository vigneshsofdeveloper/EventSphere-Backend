
package com.eventsphere.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.eventsphere.entity.Role;
import com.eventsphere.repository.RoleRepository;

@Component
public class RoleDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleDataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) {

        createRoleIfNotExists("ADMIN");
        createRoleIfNotExists("ORGANIZER");
        createRoleIfNotExists("CUSTOMER");

        System.out.println("Default roles initialized successfully!");
    }

    private void createRoleIfNotExists(String roleName) {

        if (roleRepository.findByName(roleName).isEmpty()) {
            Role role = new Role(roleName);
            roleRepository.save(role);
        }
    }
}
