package com.ecommerce.orderservice.event;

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
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private static final String TOPIC_ORDER_CREATED = "order-created";
    private static final String TOPIC_AUDIT_EVENTS  = "audit-events";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void publishOrderCreated(Long orderId, Long userId, Double amount, String status, String email, int itemCount) {
        OrderEvent event = OrderEvent.builder()
                .eventType("ORDER_CREATED")
                .orderId(orderId)
                .userId(userId)
                .amount(amount)
                .status(status)
                .paymentStatus("SUCCESS")
                .customerEmail(email)
                .itemCount(itemCount)
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();

        send(TOPIC_ORDER_CREATED, String.valueOf(orderId), event);
        publishAudit("ORDER_CREATED", "orderId=" + orderId + ", userId=" + userId + ", amount=" + amount);
    }

    public void publishOrderFailed(Long orderId, Long userId, Double amount, String reason) {
        OrderEvent event = OrderEvent.builder()
                .eventType("ORDER_FAILED")
                .orderId(orderId)
                .userId(userId)
                .amount(amount)
                .status("FAILED")
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();

        send(TOPIC_ORDER_CREATED, String.valueOf(orderId), event);
        publishAudit("ORDER_FAILED", "orderId=" + orderId + ", reason=" + reason);
    }

    private void publishAudit(String action, String details) {
        try {
            Map<String, Object> audit = new HashMap<>();
            audit.put("service", "order-service");
            audit.put("action", action);
            audit.put("details", details);
            audit.put("timestamp", LocalDateTime.now().toString());
            kafkaTemplate.send(TOPIC_AUDIT_EVENTS, UUID.randomUUID().toString(), audit);
        } catch (Exception e) {
            log.warn("Kafka audit event failed: {}", e.getMessage());
        }
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send Kafka event to topic {}: {}", topic, ex.getMessage());
                    } else {
                        log.debug("Kafka event sent to topic {} offset {}",
                                topic, result.getRecordMetadata().offset());
                    }
                });
    }
}
