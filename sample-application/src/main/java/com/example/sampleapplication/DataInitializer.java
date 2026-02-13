package com.example.sampleapplication;

import com.example.sampleapplication.entity.User;
import com.example.sampleapplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Initializing demo users...");

            User regularUser = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("password"))
                    .roles(Set.of("ROLE_USER"))
                    .enabled(true)
                    .build();
            userRepository.save(regularUser);
            log.info("Created user: username=user, password=password, roles=ROLE_USER");

            User adminUser = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin"))
                    .roles(Set.of("ROLE_USER", "ROLE_ADMIN"))
                    .enabled(true)
                    .build();
            userRepository.save(adminUser);
            log.info("Created user: username=admin, password=admin, roles=ROLE_USER,ROLE_ADMIN");

            log.info("Demo users initialized successfully!");
        }
    }
}
