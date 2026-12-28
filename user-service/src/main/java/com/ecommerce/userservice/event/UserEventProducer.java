package com.ecommerce.userservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class UserEventProducer {

    private static final Logger log = LoggerFactory.getLogger(UserEventProducer.class);

    private static final String TOPIC_SELLER_APPROVED   = "seller-approved";
    private static final String TOPIC_SELLER_REGISTERED = "seller-registered";
    private static final String TOPIC_AUDIT_EVENTS      = "audit-events";

    @Autowired(required = false)
    private KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Published when admin approves or rejects a seller.
     * Consumed by: notification-service (sends email to seller).
     */
    public void publishSellerStatusChanged(Long sellerId, String email, String name, String status, String reason) {
        if (kafkaTemplate == null) return;
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "APPROVED".equalsIgnoreCase(status) ? "SELLER_APPROVED" : "SELLER_REJECTED");
            event.put("sellerId", sellerId);
            event.put("sellerEmail", email);
            event.put("sellerName", name);
            event.put("status", status);
            event.put("reason", reason);
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("correlationId", UUID.randomUUID().toString());

            kafkaTemplate.send(TOPIC_SELLER_APPROVED, String.valueOf(sellerId), event);

            Map<String, Object> audit = new HashMap<>();
            audit.put("service", "user-service");
            audit.put("action", "SELLER_" + status);
            audit.put("details", "sellerId=" + sellerId + ", email=" + email);
            audit.put("timestamp", LocalDateTime.now().toString());
            kafkaTemplate.send(TOPIC_AUDIT_EVENTS, UUID.randomUUID().toString(), audit);
        } catch (Exception e) {
            log.warn("Failed to publish seller Kafka event: {}", e.getMessage());
        }
    }

    /**
     * Published when a new seller registers (PENDING state).
     * Consumed by: notification-service (sends admin alert email).
     * Replaces the old RestTemplate call to localhost:8085/api/notify/seller-request.
     */
    public void publishSellerRegistered(Long sellerId, String email, String name, String businessName) {
        if (kafkaTemplate == null) return;
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "SELLER_REGISTERED");
            event.put("sellerId", sellerId);
            event.put("sellerEmail", email);
            event.put("sellerName", name);
            event.put("businessName", businessName);
            event.put("timestamp", LocalDateTime.now().toString());
            event.put("correlationId", UUID.randomUUID().toString());

            kafkaTemplate.send(TOPIC_SELLER_REGISTERED, String.valueOf(sellerId), event);

            Map<String, Object> audit = new HashMap<>();
            audit.put("service", "user-service");
            audit.put("action", "SELLER_REGISTERED");
            audit.put("details", "sellerId=" + sellerId + ", email=" + email + ", business=" + businessName);
            audit.put("timestamp", LocalDateTime.now().toString());
            kafkaTemplate.send(TOPIC_AUDIT_EVENTS, UUID.randomUUID().toString(), audit);

            log.info("Seller-registered event published for sellerId={}", sellerId);
        } catch (Exception e) {
            log.warn("Failed to publish seller-registered Kafka event: {}", e.getMessage());
        }
    }
}
