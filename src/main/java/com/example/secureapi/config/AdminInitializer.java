package com.example.secureapi.config;

import com.example.secureapi.user.AppUser;
import com.example.secureapi.user.AppUserRepository;
import com.example.secureapi.user.AuthProvider;
import com.example.secureapi.user.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class AdminInitializer {

    @Bean
    public CommandLineRunner createDefaultAdmin(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword,
            @Value("${app.admin.full-name}") String adminFullName) {
        return args -> {
            if (userRepository.existsByEmail(adminEmail)) {
                return;
            }

            AppUser admin = new AppUser();
            admin.setFullName(adminFullName);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setProvider(AuthProvider.LOCAL);
            admin.setEnabled(true);
            admin.setRoles(Set.of(Role.ROLE_ADMIN));

            userRepository.save(admin);
        };
    }
}
