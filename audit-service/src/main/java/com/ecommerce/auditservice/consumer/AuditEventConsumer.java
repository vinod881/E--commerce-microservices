package com.ecommerce.auditservice.consumer;

import com.ecommerce.auditservice.dto.AuditEvent;
import com.ecommerce.auditservice.entity.AuditLog;
import com.ecommerce.auditservice.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuditEventConsumer.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @KafkaListener(topics = {"audit-events", "order-created", "payment-success", "payment-failed", "inventory-updated", "coupon-used", "seller-approved", "product-approved"}, groupId = "audit-group")
    public void consumeAuditEvent(AuditEvent event) {
        try {
            log.info("Received Audit Event: {} on {} by {}", event.getAction(), event.getEntity(), event.getUser());

            AuditLog auditLog = new AuditLog();
            auditLog.setTimestamp(event.getTimestamp() != null ? event.getTimestamp() : LocalDateTime.now());
            auditLog.setUser(event.getUser());
            auditLog.setService(event.getService());
            auditLog.setEntity(event.getEntity());
            auditLog.setEntityId(event.getEntityId());
            auditLog.setAction(event.getAction());
            auditLog.setIp(event.getIp());
            auditLog.setSuccess(event.getSuccess() != null ? event.getSuccess() : true);
            auditLog.setDetails(event.getDetails());

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to process audit event: {}", e.getMessage(), e);
        }
    }
}
