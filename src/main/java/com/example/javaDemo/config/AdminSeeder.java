
package com.example.javaDemo.config;

import com.example.javaDemo.entity.Role;
import com.example.javaDemo.entity.User;
import com.example.javaDemo.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        prefix = "app.admin",
        name = "seed-enabled",
        havingValue = "true"
)
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String username;

    @Value("${app.admin.email}")
    private String email;

    @Value("${app.admin.password}")
    private String password;

    public AdminSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        var existingUser =
                userRepository.findByUsername(username);

        if (existingUser.isPresent()) {

            if (existingUser.get().getRole() != Role.ADMIN) {
                throw new IllegalStateException(
                        "Configured admin username belongs to a non-admin user"
                );
            }

            System.out.println("Admin account already exists");
            return;
        }

        if (userRepository.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Configured admin email already exists"
            );
        }

        User admin = new User();

        admin.setUsername(username);
        admin.setEmail(email);

        admin.setPassword(
                passwordEncoder.encode(password)
        );

        admin.setRole(Role.ADMIN);

        userRepository.save(admin);

        System.out.println("Admin account created successfully");
    }
}
