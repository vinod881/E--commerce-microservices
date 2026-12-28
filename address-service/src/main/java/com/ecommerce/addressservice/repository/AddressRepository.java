package com.ecommerce.addressservice.repository;

import com.ecommerce.addressservice.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Address entity with soft delete support and user isolation.
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    /**
     * Fetch active addresses belonging to a user, newest first.
     */
    List<Address> findByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);

    /**
     * Fetch the current active default address for a user.
     */
    Optional<Address> findByUserIdAndDefaultAddressTrueAndActiveTrue(Long userId);

    /**
     * Clear the defaultAddress flag for all addresses of a user.
     * Called before setting a new default to enforce single-default rule.
     */
    @Modifying
    @Query("UPDATE Address a SET a.defaultAddress = false WHERE a.userId = :userId")
    void clearDefaultForUser(@Param("userId") Long userId);

    /**
     * Check ownership and active status — used for security guard before update/delete/view.
     */
    Optional<Address> findByIdAndUserIdAndActiveTrue(Long id, Long userId);

    /**
     * Fetch address by ID and user ID regardless of active status (for internal audits if needed).
     */
    Optional<Address> findByIdAndUserId(Long id, Long userId);

    /**
     * Count active addresses for a user.
     */
    long countByUserIdAndActiveTrue(Long userId);
}
