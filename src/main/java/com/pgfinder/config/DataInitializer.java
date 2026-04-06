package com.pgfinder.config;

import com.pgfinder.model.Role;
import com.pgfinder.model.User;
import com.pgfinder.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner run(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("student@pg.com")) {
                userRepository.save(new User("Student1", "student@pg.com", passwordEncoder.encode("password"), Role.ROLE_STUDENT));
            }
            if (!userRepository.existsByEmail("owner@pg.com")) {
                userRepository.save(new User("Owner1", "owner@pg.com", passwordEncoder.encode("password"), Role.ROLE_OWNER));
            }
        };
    }
}
