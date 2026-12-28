package com.ecommerce.couponservice.event;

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
public class CouponEventProducer {

    private static final Logger log = LoggerFactory.getLogger(CouponEventProducer.class);

    private static final String TOPIC_COUPON_USED  = "coupon-used";
    private static final String TOPIC_AUDIT_EVENTS = "audit-events";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void publishCouponUsed(String couponCode, Long userId, Double discountAmount) {
        CouponEvent event = CouponEvent.builder()
                .eventType("COUPON_USED")
                .couponCode(couponCode)
                .userId(userId)
                .discountAmount(discountAmount)
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();

        kafkaTemplate.send(TOPIC_COUPON_USED, couponCode, event);
        publishAudit("COUPON_USED", "code=" + couponCode + ", user=" + userId + ", discount=" + discountAmount);
    }

    private void publishAudit(String action, String details) {
        try {
            Map<String, Object> audit = new HashMap<>();
            audit.put("service", "coupon-service");
            audit.put("action", action);
            audit.put("details", details);
            audit.put("timestamp", LocalDateTime.now().toString());
            kafkaTemplate.send(TOPIC_AUDIT_EVENTS, UUID.randomUUID().toString(), audit);
        } catch (Exception e) {
            log.warn("Kafka audit event failed: {}", e.getMessage());
        }
    }
}
