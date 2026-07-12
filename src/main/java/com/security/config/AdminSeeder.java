package com.security.config;

import com.security.entites.User;
import com.security.entites.UserRole;
import com.security.enums.Role;
import com.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String username;

    @Value("${admin.password}")
    private String password;

    @Value("${admin.email}")
    private String email;

    @Override
    public void run (String... args) throws Exception {
        if (userRepository.existsByUsername(username)){
            log.info("Admin '{}' already exists.", username);
            return;
        }

        User admin = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .build();

        UserRole adminRole = UserRole.builder()
                .role(Role.ADMIN)
                .user(admin)
                .build();

        admin.setRoles(Set.of(adminRole));

        userRepository.save(admin);

        log.info("Admin Created '{}' with this username ",username);
    }
}
