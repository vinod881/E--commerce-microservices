package com.ecommerce.userservice.config;

import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds default accounts on application startup.
 *
 * Default credentials:
 *   Admin:    admin@ecommerce.com / Admin@123
 *   Test user: vinod@gmail.com / Test@1234
 *
 * Passwords are stored BCrypt-hashed (strength 12).
 * On each startup the admin password is re-hashed and updated to ensure
 * the hash is always consistent even after app restarts.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    @Override
    public void run(String... args) {
        // ── Admin account ─────────────────────────────────────────────────────
        String adminEmail = "admin@ecommerce.com";
        String adminRawPassword = "Admin@123";

        User admin = userRepository.findByEmail(adminEmail).orElseGet(User::new);
        admin.setName("Super Admin");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminRawPassword));
        admin.setRole("ADMIN");
        admin.setStatus("APPROVED");
        admin.setPhone("+91-0000000000");
        userRepository.save(admin);
        log.info("Admin account ensured: {} [BCrypt-hashed]", adminEmail);

        // ── Test customer account ─────────────────────────────────────────────
        String testEmail = "vinod@gmail.com";
        String testRawPassword = "Test@1234";
        if (userRepository.findByEmail(testEmail).isEmpty()) {
            User user = new User();
            user.setName("Vinod Sutar");
            user.setEmail(testEmail);
            user.setPassword(passwordEncoder.encode(testRawPassword));
            user.setRole("CUSTOMER");
            user.setStatus("APPROVED");
            user.setPhone("+91-9876543210");
            userRepository.save(user);
            log.info("Test customer seeded: {} [BCrypt-hashed]", testEmail);
        }
    }
}
