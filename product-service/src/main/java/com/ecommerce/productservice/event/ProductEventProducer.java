package com.ecommerce.productservice.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class ProductEventProducer {

    private static final Logger log = LoggerFactory.getLogger(ProductEventProducer.class);

    private static final String TOPIC_PRODUCT_APPROVED  = "product-approved";
    private static final String TOPIC_INVENTORY_UPDATED = "inventory-updated";
    private static final String TOPIC_AUDIT_EVENTS      = "audit-events";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void publishProductApproved(Long productId, Long sellerId, String productName) {
        ProductEvent event = ProductEvent.builder()
                .eventType("PRODUCT_APPROVED")
                .productId(productId)
                .sellerId(sellerId)
                .productName(productName)
                .approvalStatus("APPROVED")
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();
        send(TOPIC_PRODUCT_APPROVED, String.valueOf(productId), event);
        publishAudit("PRODUCT_APPROVED", "productId=" + productId + " seller=" + sellerId);
    }

    public void publishProductRejected(Long productId, Long sellerId, String productName, String reason) {
        ProductEvent event = ProductEvent.builder()
                .eventType("PRODUCT_REJECTED")
                .productId(productId)
                .sellerId(sellerId)
                .productName(productName)
                .approvalStatus("REJECTED")
                .reason(reason)
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();
        send(TOPIC_PRODUCT_APPROVED, String.valueOf(productId), event);
        publishAudit("PRODUCT_REJECTED", "productId=" + productId + " reason=" + reason);
    }

    public void publishStockUpdated(Long productId, Long sellerId, String productName,
                                    Integer newStock, String eventType) {
        ProductEvent event = ProductEvent.builder()
                .eventType(eventType)
                .productId(productId)
                .sellerId(sellerId)
                .productName(productName)
                .stockQuantity(newStock)
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();
        send(TOPIC_INVENTORY_UPDATED, String.valueOf(productId), event);
        publishAudit(eventType, "productId=" + productId + " stock=" + newStock);
    }

    private void publishAudit(String action, String details) {
        try {
            java.util.Map<String, Object> audit = new java.util.HashMap<>();
            audit.put("service", "product-service");
            audit.put("action", action);
            audit.put("details", details);
            audit.put("timestamp", LocalDateTime.now().toString());
            kafkaTemplate.send(TOPIC_AUDIT_EVENTS, UUID.randomUUID().toString(), audit);
        } catch (Exception e) {
            log.warn("Audit event failed: {}", e.getMessage());
        }
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send Kafka event to topic {}: {}", topic, ex.getMessage());
                    } else {
                        log.debug("Kafka event sent to topic {} partition {} offset {}",
                                topic,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
