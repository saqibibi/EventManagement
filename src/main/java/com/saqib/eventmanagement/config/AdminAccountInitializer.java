package com.saqib.eventmanagement.config;

import com.saqib.eventmanagement.entity.User;
import com.saqib.eventmanagement.enums.Role;
import com.saqib.eventmanagement.enums.UserStatus;
import com.saqib.eventmanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminAccountInitializer implements CommandLineRunner {

    public static final String ADMIN_EMAIL = "admin@eventmanagement.com";
    public static final String ADMIN_PASSWORD = "Admin@123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        userRepository.findByRole(Role.ADMIN).stream()
                .filter(user -> !ADMIN_EMAIL.equalsIgnoreCase(user.getEmail()))
                .forEach(user -> {
                    user.setRole(Role.USER);
                    user.setStatus(UserStatus.ACTIVE);
                    userRepository.save(user);
                });

        User admin = userRepository.findByEmail(ADMIN_EMAIL)
                .orElseGet(() -> User.builder()
                        .name("System Admin")
                        .email(ADMIN_EMAIL)
                        .phone("0000000000")
                        .build());

        admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.setRole(Role.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        userRepository.save(admin);
    }
}
