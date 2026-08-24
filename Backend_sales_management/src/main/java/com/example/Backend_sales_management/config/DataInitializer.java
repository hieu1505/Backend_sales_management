package com.example.Backend_sales_management.config;

import com.example.Backend_sales_management.entity.Role;
import com.example.Backend_sales_management.entity.User;
import com.example.Backend_sales_management.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        repairMissingRoles();

        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("Admin@12345"));
            admin.setFullName("System Admin");
            admin.setEmail("admin@example.com");
            admin.setRole(Role.ROLE_ADMIN);
            userRepository.save(admin);
        }
    }

    private void repairMissingRoles() {
        List<User> usersWithMissingRole = userRepository.findAll().stream()
                .filter(user -> user.getRole() == null)
                .peek(user -> user.setRole(Role.ROLE_USER))
                .toList();

        if (!usersWithMissingRole.isEmpty()) {
            userRepository.saveAll(usersWithMissingRole);
        }
    }
}
