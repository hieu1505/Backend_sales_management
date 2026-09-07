package com.example.Backend_sales_management.config;

import com.example.Backend_sales_management.entity.Permission;
import com.example.Backend_sales_management.entity.Role;
import com.example.Backend_sales_management.entity.User;
import com.example.Backend_sales_management.repository.PermissionRepository;
import com.example.Backend_sales_management.repository.RoleRepository;
import com.example.Backend_sales_management.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import jakarta.transaction.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PermissionRepository permissionRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedPermissions();
        seedRoles();
        repairMissingRoles();

        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("Admin@12345"));
            admin.setFullName("System Admin");
            admin.setEmail("admin@example.com");
            admin.setRole(requiredRole("ROLE_ADMIN"));
            userRepository.save(admin);
        } else {
            userRepository.findByUsername("admin").ifPresent(admin -> {
                admin.setRole(requiredRole("ROLE_ADMIN"));
                userRepository.save(admin);
            });
        }
    }

    private void seedPermissions() {
        List<Permission> defaults = List.of(
                new Permission("PRODUCT_READ", "Read product data"),
                new Permission("PRODUCT_MANAGE", "Create, update, and delete products"),
                new Permission("SALE_CREATE", "Create sales"),
                new Permission("SALE_READ_OWN", "Read own sales"),
                new Permission("SALE_READ_ALL", "Read all sales"),
                new Permission("USER_PROFILE", "Read authenticated user profile"),
                new Permission("ADMIN_DASHBOARD", "Access admin dashboard")
        );

        for (Permission permission : defaults) {
            if (!permissionRepository.existsByCode(permission.getCode())) {
                permissionRepository.save(permission);
            }
        }
    }

    private void seedRoles() {
        Role userRole = new Role();
        userRole.setName("ROLE_USER");
        userRole.setPermissions(loadPermissions("PRODUCT_READ", "SALE_CREATE", "SALE_READ_OWN", "USER_PROFILE"));

        Role adminRole = new Role();
        adminRole.setName("ROLE_ADMIN");
        adminRole.setPermissions(loadPermissions(
                "PRODUCT_READ",
                "PRODUCT_MANAGE",
                "SALE_CREATE",
                "SALE_READ_OWN",
                "SALE_READ_ALL",
                "USER_PROFILE",
                "ADMIN_DASHBOARD"
        ));

        if (roleRepository.existsByName(userRole.getName())) {
            roleRepository.findByName(userRole.getName()).ifPresent(existing -> {
                existing.setPermissions(userRole.getPermissions());
                roleRepository.save(existing);
            });
        } else {
            roleRepository.save(userRole);
        }

        if (roleRepository.existsByName(adminRole.getName())) {
            roleRepository.findByName(adminRole.getName()).ifPresent(existing -> {
                existing.setPermissions(adminRole.getPermissions());
                roleRepository.save(existing);
            });
        } else {
            roleRepository.save(adminRole);
        }
    }

    private void repairMissingRoles() {
        List<User> usersWithMissingRole = userRepository.findAll().stream()
                .filter(user -> user.getRole() == null)
                .peek(user -> user.setRole(requiredRole("ROLE_USER")))
                .toList();

        if (!usersWithMissingRole.isEmpty()) {
            userRepository.saveAll(usersWithMissingRole);
        }
    }

    private Set<Permission> loadPermissions(String... codes) {
        return Arrays.stream(codes)
                .map(code -> permissionRepository.findByCode(code)
                        .orElseThrow(() -> new IllegalStateException("Missing permission: " + code)))
                .collect(Collectors.toSet());
    }

    private Role requiredRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Missing role: " + roleName));
    }
}
