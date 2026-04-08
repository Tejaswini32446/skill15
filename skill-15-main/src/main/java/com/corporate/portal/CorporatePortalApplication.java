package com.corporate.portal;

import com.corporate.portal.entity.Role;
import com.corporate.portal.entity.User;
import com.corporate.portal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Corporate Portal Application
 * Demonstrates JWT-based Authentication and Role-Based Access Control (RBAC)
 *
 * Default Users seeded at startup:
 *   ADMIN  -> username: admin   | password: admin123
 *   EMPLOYEE -> username: john  | password: john123
 */
@SpringBootApplication
public class CorporatePortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(CorporatePortalApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  Corporate Portal Started on port 8080");
        System.out.println("  H2 Console: http://localhost:8080/h2-console");
        System.out.println("  Login URL : POST http://localhost:8080/login");
        System.out.println("========================================\n");
    }

    /**
     * Seed initial users into the H2 in-memory database on startup.
     */
    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Create ADMIN user
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
                System.out.println("[INIT] ADMIN user created -> username: admin | password: admin123");
            }

            // Create EMPLOYEE user
            if (userRepository.findByUsername("john").isEmpty()) {
                User employee = new User();
                employee.setUsername("john");
                employee.setPassword(passwordEncoder.encode("john123"));
                employee.setRole(Role.EMPLOYEE);
                userRepository.save(employee);
                System.out.println("[INIT] EMPLOYEE user created -> username: john | password: john123");
            }
        };
    }
}
