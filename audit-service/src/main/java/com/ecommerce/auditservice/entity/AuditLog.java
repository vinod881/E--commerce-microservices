package com.ecommerce.auditservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "audit_logs",
    indexes = {
        @Index(name = "idx_audit_user", columnList = "user"),
        @Index(name = "idx_audit_entity", columnList = "entity, entityId"),
        @Index(name = "idx_audit_timestamp", columnList = "timestamp")
    }
)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    private String user;
    private String service;
    private String entity;
    private String entityId;
    private String action;
    private String ip;
    private Boolean success;
    
    @Column(columnDefinition = "TEXT")
    private String details;

    public AuditLog() {}

    public Long getId() { return id; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getUser() { return user; }
    public String getService() { return service; }
    public String getEntity() { return entity; }
    public String getEntityId() { return entityId; }
    public String getAction() { return action; }
    public String getIp() { return ip; }
    public Boolean getSuccess() { return success; }
    public String getDetails() { return details; }

    public void setId(Long id) { this.id = id; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setUser(String user) { this.user = user; }
    public void setService(String service) { this.service = service; }
    public void setEntity(String entity) { this.entity = entity; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public void setAction(String action) { this.action = action; }
    public void setIp(String ip) { this.ip = ip; }
    public void setSuccess(Boolean success) { this.success = success; }
    public void setDetails(String details) { this.details = details; }
}
