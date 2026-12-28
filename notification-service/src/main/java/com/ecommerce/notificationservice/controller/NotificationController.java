package com.ecommerce.notificationservice.controller;

import com.ecommerce.notificationservice.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Notification service controller.
 *
 * Receives events from other microservices, stores them in memory,
 * and automatically sends transactional emails via EmailService (Gmail SMTP).
 *
 * Endpoints:
 *   POST /api/notify                       → order confirmation notification & email
 *   POST /api/notify/payment-event         → payment success / failure notification & email
 *   POST /api/notify/forgot-password       → password reset email
 *   POST /api/notify/seller-request        → new seller registration pending approval
 *   POST /api/notify/seller-status         → seller approval/rejection result & email
 *   POST /api/notify/product-event         → product lifecycle result & email
 *   GET  /api/notify/admin/pending         → admin views pending seller registrations
 *   GET  /api/notify/admin/pending-products→ admin views pending product uploads
 *   GET  /api/notify/admin/all             → admin views all notifications
 */
@RestController
@RequestMapping("/api/notify")
public class NotificationController {

    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private EmailService emailService;

    /**
     * In-memory notification store.
     * CopyOnWriteArrayList is thread-safe for concurrent reads/writes.
     */
    private final List<Map<String, Object>> notifications = new CopyOnWriteArrayList<>();

    // ─── 1. Order Notification & Email ────────────────────────────────────────

    /**
     * Triggered when an order is confirmed.
     * Supports params: orderId, message, and optional customerEmail, amount.
     */
    @PostMapping
    public ResponseEntity<String> sendNotification(@RequestParam Long orderId,
                                                   @RequestParam String message,
                                                   @RequestParam(required = false) String customerEmail,
                                                   @RequestParam(required = false) Double amount) {
        logger.info("📦 Order Notification | orderId={} | {}", orderId, message);
        Map<String, Object> notification = Map.of(
                "type", "ORDER",
                "orderId", orderId,
                "message", message,
                "timestamp", LocalDateTime.now().toString()
        );
        notifications.add(notification);

        // Automatically send Order Confirmation Email if email is supplied, or default test recipient
        if (customerEmail != null && !customerEmail.isBlank()) {
            emailService.sendOrderConfirmationEmail(customerEmail, orderId, amount, message);
        }

        return ResponseEntity.ok("Notification sent successfully");
    }

    // ─── 2. Payment Success / Failure Notification & Email ────────────────────

    /**
     * Triggered on payment event.
     * Body: { "orderId": 1, "amount": 99.99, "status": "SUCCESS"|"FAILED",
     *         "customerEmail": "...", "transactionId": "...", "reason": "..." }
     */
    @PostMapping("/payment-event")
    public ResponseEntity<String> paymentEventNotification(@RequestBody Map<String, Object> payload) {
        payload = new java.util.HashMap<>(payload);
        payload.put("type", "PAYMENT_EVENT");
        payload.put("timestamp", LocalDateTime.now().toString());
        notifications.add(payload);

        Long orderId = payload.get("orderId") != null ? Long.valueOf(payload.get("orderId").toString()) : null;
        Double amount = payload.get("amount") != null ? Double.valueOf(payload.get("amount").toString()) : 0.0;
        String status = (String) payload.getOrDefault("status", "SUCCESS");
        String customerEmail = (String) payload.get("customerEmail");
        String transactionId = (String) payload.get("transactionId");
        String reason = (String) payload.get("reason");

        if (customerEmail != null && !customerEmail.isBlank()) {
            if ("SUCCESS".equalsIgnoreCase(status)) {
                emailService.sendPaymentSuccessEmail(customerEmail, orderId, amount, transactionId);
            } else {
                emailService.sendPaymentFailureEmail(customerEmail, orderId, amount, reason);
            }
        }

        return ResponseEntity.ok("Payment notification processed.");
    }

    // ─── 3. Forgot Password Email ─────────────────────────────────────────────

    /**
     * Triggered when a user requests a password reset.
     * Body: { "email": "...", "resetToken": "..." }
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPasswordNotification(@RequestBody Map<String, Object> payload) {
        String email = (String) payload.get("email");
        String resetToken = (String) payload.get("resetToken");

        if (email != null && !email.isBlank()) {
            emailService.sendForgotPasswordEmail(email, resetToken != null ? resetToken : "RESET-" + System.currentTimeMillis());
            return ResponseEntity.ok("Password reset email dispatched.");
        }
        return ResponseEntity.badRequest().body("Email is required.");
    }

    // ─── 4. Seller Registration Notification ──────────────────────────────────

    /**
     * Triggered when a seller submits a registration request.
     * Admin must review and approve/reject via user-service AdminController.
     */
    @PostMapping("/seller-request")
    public ResponseEntity<String> sellerRegistrationRequest(@RequestBody Map<String, Object> payload) {
        payload = new java.util.HashMap<>(payload);
        payload.put("type", "SELLER_REGISTRATION_REQUEST");
        payload.put("status", "PENDING_ADMIN_REVIEW");
        payload.put("timestamp", LocalDateTime.now().toString());

        notifications.add(payload);

        logger.warn("🔔 ADMIN ALERT | New seller registration request!");
        logger.warn("   Seller ID    : {}", payload.get("sellerId"));
        logger.warn("   Name         : {}", payload.get("sellerName"));
        logger.warn("   Email        : {}", payload.get("sellerEmail"));
        logger.warn("   Business     : {}", payload.get("businessName"));
        logger.warn("   Message      : {}", payload.get("message"));

        return ResponseEntity.ok("Admin notified about new seller registration request.");
    }

    // ─── 5. Seller Approval / Rejection Notification & Email ─────────────────

    /**
     * Triggered when admin approves or rejects a seller.
     * Automatically sends approval/rejection email to the seller.
     */
    @PostMapping("/seller-status")
    public ResponseEntity<String> sellerStatusUpdate(@RequestBody Map<String, Object> payload) {
        payload = new java.util.HashMap<>(payload);
        payload.put("type", "SELLER_STATUS_UPDATE");
        payload.put("timestamp", LocalDateTime.now().toString());

        notifications.add(payload);

        String eventType = (String) payload.get("eventType");
        String action = (String) payload.get("action");
        String sellerEmail = (String) payload.get("sellerEmail");
        String sellerName = (String) payload.getOrDefault("sellerName", "Seller");
        String businessName = (String) payload.getOrDefault("businessName", "Your Business");
        String message = (String) payload.get("message");

        // Automatically send email based on approval or rejection
        if (sellerEmail != null && !sellerEmail.isBlank()) {
            if ("SELLER_APPROVED".equalsIgnoreCase(eventType) || "approved".equalsIgnoreCase(action)) {
                emailService.sendSellerApprovalEmail(sellerEmail, sellerName, businessName);
            } else if ("SELLER_REJECTED".equalsIgnoreCase(eventType) || "rejected".equalsIgnoreCase(action)) {
                emailService.sendSellerRejectionEmail(sellerEmail, sellerName, message);
            }
        }

        return ResponseEntity.ok("Seller status notification recorded and email triggered.");
    }

    // ─── 6. Product Lifecycle Notifications & Email ──────────────────────────

    /**
     * Triggered when a product is uploaded, approved, rejected, or becomes out of stock.
     * Automatically sends approval/rejection email to the seller.
     */
    @PostMapping("/product-event")
    public ResponseEntity<String> productEventNotification(@RequestBody Map<String, Object> payload) {
        payload = new java.util.HashMap<>(payload);
        String eventType = (String) payload.getOrDefault("eventType", "PRODUCT_EVENT");
        payload.put("type", eventType);
        payload.put("timestamp", LocalDateTime.now().toString());

        notifications.add(payload);

        String sellerEmail = (String) payload.get("sellerEmail");
        String productName = (String) payload.getOrDefault("productName", "Product");
        Long productId = payload.get("productId") != null ? Long.valueOf(payload.get("productId").toString()) : null;
        String reason = (String) payload.get("reason");

        switch (eventType) {
            case "PRODUCT_UPLOADED" -> {
                payload.put("status", "PENDING_PRODUCT_REVIEW");
                logger.warn("📦 ADMIN ALERT | New product uploaded awaiting approval!");
                logger.warn("   Seller ID: {}", payload.get("sellerId"));
                logger.warn("   Details  : {}", payload.get("message"));
            }
            case "PRODUCT_APPROVED" -> {
                logger.info("✅ Product approved | sellerId={} | {}", payload.get("sellerId"), payload.get("message"));
                if (sellerEmail != null && !sellerEmail.isBlank()) {
                    emailService.sendProductApprovalEmail(sellerEmail, productName, productId);
                }
            }
            case "PRODUCT_REJECTED" -> {
                logger.info("❌ Product rejected | sellerId={} | {}", payload.get("sellerId"), payload.get("message"));
                if (sellerEmail != null && !sellerEmail.isBlank()) {
                    emailService.sendProductRejectionEmail(sellerEmail, productName, productId, reason);
                }
            }
            case "PRODUCT_OUT_OF_STOCK" -> {
                logger.warn("⚠️ Product out of stock | sellerId={} | {}", payload.get("sellerId"), payload.get("message"));
            }
            default -> {
                logger.info("ℹ️ Product event [{}] | sellerId={} | {}", eventType, payload.get("sellerId"), payload.get("message"));
            }
        }

        return ResponseEntity.ok("Product event notification recorded.");
    }

    // ─── Admin View Notifications ─────────────────────────────────────────────

    /** Admin endpoint: view all PENDING_ADMIN_REVIEW seller registration requests. */
    @GetMapping("/admin/pending")
    public ResponseEntity<List<Map<String, Object>>> getPendingSellerRequests() {
        List<Map<String, Object>> pending = new ArrayList<>();
        for (Map<String, Object> n : notifications) {
            if ("SELLER_REGISTRATION_REQUEST".equals(n.get("type"))
                    && "PENDING_ADMIN_REVIEW".equals(n.get("status"))) {
                pending.add(n);
            }
        }
        return ResponseEntity.ok(pending);
    }

    /** Admin endpoint: view all pending product upload review requests. */
    @GetMapping("/admin/pending-products")
    public ResponseEntity<List<Map<String, Object>>> getPendingProductNotifications() {
        List<Map<String, Object>> pending = new ArrayList<>();
        for (Map<String, Object> n : notifications) {
            if ("PRODUCT_UPLOADED".equals(n.get("type"))
                    && "PENDING_PRODUCT_REVIEW".equals(n.get("status"))) {
                pending.add(n);
            }
        }
        return ResponseEntity.ok(pending);
    }

    /** Admin endpoint: view all notifications. */
    @GetMapping("/admin/all")
    public ResponseEntity<List<Map<String, Object>>> getAllNotifications() {
        return ResponseEntity.ok(new ArrayList<>(notifications));
    }
}

