package com.ecommerce.notificationservice.consumer;

import com.ecommerce.notificationservice.service.EmailService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Event-Driven Kafka Consumer for Notifications.
 * Consumes:
 *  - order-created
 *  - payment-success
 *  - payment-failed
 *  - product-approved
 *  - notification
 *
 * Implements:
 *  - Idempotent processing (duplicate event detection)
 *  - Graceful handling and async transactional email delivery
 */
@Component
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    @Autowired
    private EmailService emailService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // In-memory bounded idempotency cache to prevent duplicate email sends
    private final Set<String> processedEvents = Collections.newSetFromMap(new ConcurrentHashMap<>() {
        @Override
        public java.lang.Boolean put(String key, java.lang.Boolean value) {
            if (size() > 5000) {
                clear();
            }
            return super.put(key, value);
        }
    });

    @KafkaListener(topics = "order-created", groupId = "notification-group")
    public void consumeOrderCreated(String payload) {
        log.info("Kafka consumer received order-created event: {}", payload);
        try {
            JsonNode node = objectMapper.readTree(payload);
            String eventKey = "order-" + node.path("orderId").asLong() + "-" + node.path("eventType").asText();
            if (!processedEvents.add(eventKey)) {
                log.info("Duplicate order event ignored: {}", eventKey);
                return;
            }

            Long orderId = node.path("orderId").asLong();
            Double amount = node.path("amount").asDouble();
            String email = node.path("customerEmail").asText();

            if (email != null && !email.isBlank() && !"null".equalsIgnoreCase(email)) {
                emailService.sendOrderConfirmationEmail(
                        email,
                        orderId,
                        amount,
                        "Your order #" + orderId + " has been successfully confirmed and placed."
                );
            }
        } catch (Exception e) {
            log.error("Failed to process order-created Kafka event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "payment-success", groupId = "notification-group")
    public void consumePaymentSuccess(String payload) {
        log.info("Kafka consumer received payment-success event: {}", payload);
        try {
            JsonNode node = objectMapper.readTree(payload);
            Long orderId = node.path("orderId").asLong();
            String eventKey = "pay-success-" + orderId;
            if (!processedEvents.add(eventKey)) {
                return;
            }

            Double amount = node.path("amount").asDouble();
            String txnId = node.path("transactionId").asText();
            String email = node.path("customerEmail").asText();

            if (email != null && !email.isBlank()) {
                emailService.sendPaymentSuccessEmail(email, orderId, amount, txnId);
            }
        } catch (Exception e) {
            log.error("Failed to process payment-success Kafka event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "payment-failed", groupId = "notification-group")
    public void consumePaymentFailed(String payload) {
        log.info("Kafka consumer received payment-failed event: {}", payload);
        try {
            JsonNode node = objectMapper.readTree(payload);
            Long orderId = node.path("orderId").asLong();
            String eventKey = "pay-fail-" + orderId;
            if (!processedEvents.add(eventKey)) {
                return;
            }

            Double amount = node.path("amount").asDouble();
            String reason = node.path("reason").asText();
            String email = node.path("customerEmail").asText();

            if (email != null && !email.isBlank()) {
                emailService.sendPaymentFailureEmail(email, orderId, amount, reason);
            }
        } catch (Exception e) {
            log.error("Failed to process payment-failed Kafka event: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "product-approved", groupId = "notification-group")
    public void consumeProductApproved(String payload) {
        log.info("Kafka consumer received product-approved event: {}", payload);
        try {
            JsonNode node = objectMapper.readTree(payload);
            String eventType = node.path("eventType").asText();
            Long productId = node.path("productId").asLong();
            String productName = node.path("productName").asText();
            String sellerEmail = "seller" + node.path("sellerId").asLong() + "@marketplace.com";

            if ("PRODUCT_APPROVED".equalsIgnoreCase(eventType)) {
                emailService.sendProductApprovalEmail(sellerEmail, productName, productId);
            } else if ("PRODUCT_REJECTED".equalsIgnoreCase(eventType)) {
                String reason = node.path("reason").asText();
                emailService.sendProductRejectionEmail(sellerEmail, productName, productId, reason);
            }
        } catch (Exception e) {
            log.error("Failed to process product-approved Kafka event: {}", e.getMessage(), e);
        }
    }
}
