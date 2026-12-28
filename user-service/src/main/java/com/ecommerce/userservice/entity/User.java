package com.ecommerce.userservice.entity;

import jakarta.persistence.*;

/**
 * User entity representing CUSTOMER, SELLER, and ADMIN roles.
 *
 * Roles:
 *   CUSTOMER  - can browse and order; registers directly (APPROVED immediately)
 *   SELLER    - must be approved by ADMIN before they can login/upload products
 *   ADMIN     - pre-seeded; approves sellers and product listings
 *
 * Status lifecycle for SELLER:
 *   PENDING  → APPROVED (admin approves)  → can login
 *   PENDING  → REJECTED (admin rejects)   → cannot login
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    /**
     * Role values: CUSTOMER | SELLER | ADMIN
     */
    @Column(nullable = false)
    private String role;

    /**
     * Account status: PENDING | APPROVED | REJECTED
     * CUSTOMER and ADMIN are APPROVED immediately on creation.
     * SELLER starts as PENDING until an ADMIN approves.
     */
    @Column(nullable = false)
    private String status = "PENDING";

    /** Optional business name for sellers */
    private String businessName;

    /** Optional phone number */
    private String phone;

    public User() {}

    // ─── Getters & Setters ──────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
