package com.ecommerce.userservice.repository;

import com.ecommerce.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    /** Find all users with a given role (e.g. "SELLER", "CUSTOMER"). */
    List<User> findByRole(String role);

    /** Find all users with a given role AND status (e.g. SELLER + PENDING). */
    List<User> findByRoleAndStatus(String role, String status);
}

