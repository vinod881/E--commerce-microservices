package com.ecommerce.paymentservice.event;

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
public class PaymentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventProducer.class);

    private static final String TOPIC_PAYMENT_SUCCESS = "payment-success";
    private static final String TOPIC_PAYMENT_FAILED  = "payment-failed";
    private static final String TOPIC_AUDIT_EVENTS    = "audit-events";

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPaymentSuccess(Long paymentId, Long orderId, Double amount, String transactionId, String email) {
        PaymentEvent event = PaymentEvent.builder()
                .eventType("PAYMENT_SUCCESS")
                .paymentId(paymentId)
                .orderId(orderId)
                .amount(amount)
                .status("SUCCESS")
                .transactionId(transactionId)
                .customerEmail(email)
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();

        kafkaTemplate.send(TOPIC_PAYMENT_SUCCESS, String.valueOf(orderId), event);
        publishAudit("PAYMENT_SUCCESS", "orderId=" + orderId + ", amount=" + amount + ", txn=" + transactionId);
    }

    public void publishPaymentFailed(Long paymentId, Long orderId, Double amount, String reason, String email) {
        PaymentEvent event = PaymentEvent.builder()
                .eventType("PAYMENT_FAILED")
                .paymentId(paymentId)
                .orderId(orderId)
                .amount(amount)
                .status("FAILED")
                .reason(reason)
                .customerEmail(email)
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();

        kafkaTemplate.send(TOPIC_PAYMENT_FAILED, String.valueOf(orderId), event);
        publishAudit("PAYMENT_FAILED", "orderId=" + orderId + ", reason=" + reason);
    }

    private void publishAudit(String action, String details) {
        try {
            Map<String, Object> audit = new HashMap<>();
            audit.put("service", "payment-service");
            audit.put("action", action);
            audit.put("details", details);
            audit.put("timestamp", LocalDateTime.now().toString());
            kafkaTemplate.send(TOPIC_AUDIT_EVENTS, UUID.randomUUID().toString(), audit);
        } catch (Exception e) {
            log.warn("Kafka audit event failed: {}", e.getMessage());
        }
    }
}
