
package com.abhi_project.book_my_show.security.initializer;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.abhi_project.book_my_show.user.entity.User;
import com.abhi_project.book_my_show.user.enums.Role;
import com.abhi_project.book_my_show.user.repository.UserRepository;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final boolean enabled;

    private final String adminEmail;

    private final String adminPassword;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,

            @Value("${app.admin.enabled:false}")
            boolean enabled,

            @Value("${app.admin.email:}")
            String adminEmail,

            @Value("${app.admin.password:}")
            String adminPassword) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {

        if (!enabled) {
            return;
        }

        String email = adminEmail
                .strip()
                .toLowerCase(Locale.ROOT);

        if (email.isBlank()
                || !email.contains("@")
                || email.length() > 254) {

            throw new IllegalStateException(
                    "Valid administrator email is required"
            );
        }

        var existingUser =
                userRepository.findByEmailIgnoreCase(email);

        if (existingUser.isPresent()) {

            if (existingUser.get().getRole() != Role.ADMIN) {

                throw new IllegalStateException(
                        "Administrator email belongs to a customer"
                );
            }

            logger.info("Administrator account already exists");

            return;
        }

        if (adminPassword.isBlank()
                || adminPassword.length() < 12
                || adminPassword.getBytes(
                    StandardCharsets.UTF_8
                ).length > 72) {

            throw new IllegalStateException(
                    "Administrator password must contain "
                    + "at least 12 characters and at most 72 UTF-8 bytes"
            );
        }

        User admin = new User(
                "System Administrator",
                email,
                passwordEncoder.encode(adminPassword),
                null,
                Role.ADMIN
        );

        userRepository.saveAndFlush(admin);

        logger.info("Administrator account created successfully");
    }
}
