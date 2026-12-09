package com.project.Insurance.Config;

import com.project.Insurance.Entity.User;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createDefaultUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.findByEmail("admin@insurance.com")
                    .isEmpty()) {

                User admin = new User();

                admin.setName("System Administrator");
                admin.setEmail("admin@insurance.com");
                admin.setPasswordHash(
                        passwordEncoder.encode("Admin@123")
                );
                admin.setRole(Role.ADMIN);
                admin.setActive(true);

                userRepository.save(admin);
            }

            if (userRepository.findByEmail("agent@insurance.com")
                    .isEmpty()) {

                User agent = new User();

                agent.setName("Insurance Agent");
                agent.setEmail("agent@insurance.com");
                agent.setPasswordHash(
                        passwordEncoder.encode("Agent@123")
                );
                agent.setRole(Role.AGENT);
                agent.setActive(true);

                userRepository.save(agent);
            }
        };
    }
}