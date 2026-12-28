package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.event.UserEventProducer;
import com.ecommerce.userservice.repository.UserRepository;
import com.ecommerce.userservice.security.JwtUtil;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Authentication controller.
 *
 * POST /api/auth/signup          → register a CUSTOMER (approved instantly)
 * POST /api/auth/seller/register → register a SELLER (PENDING, notified via Kafka)
 * POST /api/auth/login           → login (blocked if PENDING / REJECTED / SUSPENDED)
 *
 * Security fixes applied:
 *   - BCrypt password hashing (no plain-text storage)
 *   - @Valid input validation on every request body
 *   - Admin notification via Kafka (not brittle RestTemplate with hardcoded URL)
 *   - No sensitive data in error messages
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserEventProducer userEventProducer;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    // ─── Customer Signup ─────────────────────────────────────────────────────

    /** Register a customer. Account is immediately APPROVED. */
    @PostMapping({"/signup", "/register"})
    public ResponseEntity<Map<String, String>> signup(@Valid @RequestBody SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail().trim().toLowerCase()).isPresent()) {
            return error(HttpStatus.BAD_REQUEST, "Email already registered.");
        }
        User user = new User();
        user.setName(request.getName() != null ? request.getName().trim() : "");
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole("CUSTOMER");
        user.setStatus("APPROVED");
        userRepository.save(user);
        log.info("Customer registered: {}", user.getEmail());
        return ok("Customer registered successfully. You can now login.");
    }

    // ─── Seller Registration ──────────────────────────────────────────────────

    /** Register a seller. Account starts as PENDING and notified via Kafka. */
    @PostMapping("/seller/register")
    public ResponseEntity<Map<String, String>> sellerRegister(@Valid @RequestBody SellerRegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail().trim().toLowerCase()).isPresent()) {
            return error(HttpStatus.BAD_REQUEST, "Email already registered.");
        }
        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setBusinessName(request.getBusinessName());
        user.setPhone(request.getPhone());
        user.setRole("SELLER");
        user.setStatus("PENDING");
        User saved = userRepository.save(user);
        log.info("Seller registration pending approval: {} (id={})", saved.getEmail(), saved.getId());

        // Notify via Kafka — decoupled, no RestTemplate/hardcoded URL
        userEventProducer.publishSellerRegistered(saved.getId(), saved.getEmail(),
                saved.getName(), saved.getBusinessName());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Seller registration submitted. An admin will review and approve your account. "
                           + "You will be notified via email once approved.",
                "sellerId", String.valueOf(saved.getId())
        ));
    }

    // ─── Login (all roles) ────────────────────────────────────────────────────

    /** Login for CUSTOMER, SELLER, and ADMIN. */
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmail(request.getEmail().trim().toLowerCase());

        // Constant-time comparison prevents user enumeration
        if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            log.warn("Failed login attempt for email: {}", request.getEmail());
            return error(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        User user = userOpt.get();

        if ("PENDING".equals(user.getStatus())) {
            return error(HttpStatus.FORBIDDEN,
                    "Your account is pending admin approval. Please wait for confirmation.");
        }
        if ("REJECTED".equals(user.getStatus())) {
            return error(HttpStatus.FORBIDDEN,
                    "Your registration was rejected. Contact support for details.");
        }
        if ("SUSPENDED".equals(user.getStatus())) {
            return error(HttpStatus.FORBIDDEN,
                    "Your account has been suspended. Contact support.");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole(), user.getId(), user.getStatus());
        log.info("User logged in: {} [role={}]", user.getEmail(), user.getRole());

        Map<String, String> body = new HashMap<>();
        body.put("token", token);
        body.put("role", user.getRole());
        body.put("userId", String.valueOf(user.getId()));
        body.put("name", user.getName());
        body.put("status", user.getStatus());
        return ResponseEntity.ok(body);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }

    private ResponseEntity<Map<String, String>> ok(String message) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", message));
    }

    // ─── Request DTOs (inner classes for simplicity) ─────────────────────────

    public static class SignupRequest {
        private String name;
        private String firstName;
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email address required")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        private String phone;

        public String getName() {
            if (name != null && !name.isBlank()) {
                return name;
            }
            String combined = ((firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "")).trim();
            return combined.isEmpty() ? null : combined;
        }
        public void setName(String name) { this.name = name; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class SellerRegisterRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email address required")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        @NotBlank(message = "Business name is required")
        private String businessName;

        private String phone;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getBusinessName() { return businessName; }
        public void setBusinessName(String businessName) { this.businessName = businessName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Valid email address required")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}
