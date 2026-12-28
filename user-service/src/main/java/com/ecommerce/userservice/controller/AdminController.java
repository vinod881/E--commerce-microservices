package com.ecommerce.userservice.controller;

import com.ecommerce.userservice.entity.User;
import com.ecommerce.userservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Admin-only controller for managing SELLER registrations.
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │  ARCHITECTURAL NOTE                                                  │
 * │                                                                      │
 * │  Product approval is handled DIRECTLY by product-service.           │
 * │  The API Gateway routes /api/admin/products/** → product-service.   │
 * │  This controller does NOT proxy product calls — each service owns   │
 * │  its own data (loose coupling / single responsibility).             │
 * └─────────────────────────────────────────────────────────────────────┘
 *
 * Seller status values:
 *   PENDING   → registered, awaiting admin review
 *   APPROVED  → can login and upload products
 *   REJECTED  → registration denied (cannot login)
 *   SUSPENDED → temporarily blocked by admin (cannot login until reinstated)
 *
 * Endpoints (all require ADMIN JWT):
 *   GET  /api/admin/sellers/pending          → list PENDING sellers
 *   GET  /api/admin/sellers                  → list all sellers
 *   PUT  /api/admin/sellers/{id}/approve     → approve seller
 *   PUT  /api/admin/sellers/{id}/reject      → reject seller
 *   PUT  /api/admin/sellers/{id}/suspend     → suspend an active seller
 *   PUT  /api/admin/sellers/{id}/reinstate   → reinstate a suspended seller
 */
@RestController
@RequestMapping("/api/admin/sellers")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.ecommerce.userservice.event.UserEventProducer userEventProducer;

    private final RestTemplate restTemplate = new RestTemplate();

    // ═══════════════════════════════════════════════════════════════════════
    //  SELLER QUERIES
    // ═══════════════════════════════════════════════════════════════════════

    /** All sellers awaiting first-time approval. */
    @GetMapping("/pending")
    public ResponseEntity<List<User>> getPendingSellers() {
        return ResponseEntity.ok(userRepository.findByRoleAndStatus("SELLER", "PENDING"));
    }

    /** All sellers regardless of status. */
    @GetMapping
    public ResponseEntity<List<User>> getAllSellers() {
        return ResponseEntity.ok(userRepository.findByRole("SELLER"));
    }

    /** Sellers by a specific status (PENDING / APPROVED / REJECTED / SUSPENDED). */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<User>> getSellersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(userRepository.findByRoleAndStatus("SELLER", status.toUpperCase()));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  SELLER APPROVAL ACTIONS
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Approve a PENDING seller.
     * The seller's status changes to APPROVED and they can now login.
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<Map<String, String>> approveSeller(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty() || !"SELLER".equals(userOpt.get().getRole())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Seller not found with id: " + id));
        }
        User seller = userOpt.get();
        if ("APPROVED".equals(seller.getStatus())) {
            return ResponseEntity.ok(Map.of("message", "Seller is already approved."));
        }
        seller.setStatus("APPROVED");
        userRepository.save(seller);
        log.info("✅ Admin APPROVED seller: {} (id={})", seller.getEmail(), id);

        userEventProducer.publishSellerStatusChanged(id, seller.getEmail(), seller.getName(), "APPROVED", null);
        notifySeller(seller, "SELLER_APPROVED",
                "🎉 Congratulations! Your seller account has been approved. "
                + "You can now login and start uploading products.");

        return ResponseEntity.ok(Map.of(
                "message", "Seller approved. They can now login and upload products.",
                "sellerId", String.valueOf(id),
                "sellerEmail", seller.getEmail(),
                "newStatus", "APPROVED"
        ));
    }

    /**
     * Reject a PENDING seller registration.
     * Status → REJECTED. They cannot login.
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<Map<String, String>> rejectSeller(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Your registration did not meet our requirements.") String reason) {

        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty() || !"SELLER".equals(userOpt.get().getRole())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Seller not found with id: " + id));
        }
        User seller = userOpt.get();
        seller.setStatus("REJECTED");
        userRepository.save(seller);
        log.info("❌ Admin REJECTED seller: {} (id={}). Reason: {}", seller.getEmail(), id, reason);

        userEventProducer.publishSellerStatusChanged(id, seller.getEmail(), seller.getName(), "REJECTED", reason);
        notifySeller(seller, "SELLER_REJECTED",
                "Your seller registration was rejected. Reason: " + reason
                + ". Contact support if you believe this is a mistake.");

        return ResponseEntity.ok(Map.of(
                "message", "Seller registration rejected.",
                "sellerId", String.valueOf(id),
                "sellerEmail", seller.getEmail(),
                "newStatus", "REJECTED",
                "reason", reason
        ));
    }

    /**
     * Suspend an APPROVED seller.
     * Status → SUSPENDED. They cannot login until reinstated.
     * Use this for policy violations without permanently deleting the account.
     */
    @PutMapping("/{id}/suspend")
    public ResponseEntity<Map<String, String>> suspendSeller(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Your account has been suspended pending review.") String reason) {

        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty() || !"SELLER".equals(userOpt.get().getRole())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Seller not found with id: " + id));
        }
        User seller = userOpt.get();
        if ("SUSPENDED".equals(seller.getStatus())) {
            return ResponseEntity.ok(Map.of("message", "Seller is already suspended."));
        }
        seller.setStatus("SUSPENDED");
        userRepository.save(seller);
        log.warn("⚠️ Admin SUSPENDED seller: {} (id={}). Reason: {}", seller.getEmail(), id, reason);

        notifySeller(seller, "SELLER_SUSPENDED",
                "⚠️ Your seller account has been temporarily suspended. Reason: " + reason
                + ". Contact support for further information.");

        return ResponseEntity.ok(Map.of(
                "message", "Seller account suspended.",
                "sellerId", String.valueOf(id),
                "sellerEmail", seller.getEmail(),
                "newStatus", "SUSPENDED",
                "reason", reason
        ));
    }

    /**
     * Reinstate a SUSPENDED seller.
     * Status → APPROVED. They can login again.
     */
    @PutMapping("/{id}/reinstate")
    public ResponseEntity<Map<String, String>> reinstateSeller(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty() || !"SELLER".equals(userOpt.get().getRole())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Seller not found with id: " + id));
        }
        User seller = userOpt.get();
        if (!"SUSPENDED".equals(seller.getStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Seller is not currently suspended. Status: " + seller.getStatus()));
        }
        seller.setStatus("APPROVED");
        userRepository.save(seller);
        log.info("✅ Admin REINSTATED seller: {} (id={})", seller.getEmail(), id);

        notifySeller(seller, "SELLER_REINSTATED",
                "✅ Your seller account has been reinstated. You can now login again.");

        return ResponseEntity.ok(Map.of(
                "message", "Seller account reinstated. They can login again.",
                "sellerId", String.valueOf(id),
                "sellerEmail", seller.getEmail(),
                "newStatus", "APPROVED"
        ));
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void notifySeller(User seller, String eventType, String message) {
        try {
            String url = "http://localhost:8085/api/notify/seller-status";
            Map<String, Object> payload = Map.of(
                    "eventType", eventType,
                    "sellerId", seller.getId(),
                    "sellerEmail", seller.getEmail(),
                    "sellerName", seller.getName(),
                    "message", message
            );
            restTemplate.postForObject(url, payload, String.class);
        } catch (Exception e) {
            log.warn("Could not send seller notification [{}]: {}", eventType, e.getMessage());
        }
    }
}

