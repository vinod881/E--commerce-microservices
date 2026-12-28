package com.ecommerce.auditservice.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public class AuditEvent implements Serializable {

    private String user;
    private String service;
    private String entity;
    private String entityId;
    private String action;
    private String ip;
    private Boolean success;
    private String details;
    private LocalDateTime timestamp;

    public AuditEvent() {
        this.timestamp = LocalDateTime.now();
    }

    public AuditEvent(String user, String service, String entity, String entityId,
                      String action, String ip, Boolean success, String details) {
        this.user = user;
        this.service = service;
        this.entity = entity;
        this.entityId = entityId;
        this.action = action;
        this.ip = ip;
        this.success = success;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }

    public String getUser() { return user; }
    public String getService() { return service; }
    public String getEntity() { return entity; }
    public String getEntityId() { return entityId; }
    public String getAction() { return action; }
    public String getIp() { return ip; }
    public Boolean getSuccess() { return success; }
    public String getDetails() { return details; }
    public LocalDateTime getTimestamp() { return timestamp; }

    public void setUser(String user) { this.user = user; }
    public void setService(String service) { this.service = service; }
    public void setEntity(String entity) { this.entity = entity; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public void setAction(String action) { this.action = action; }
    public void setIp(String ip) { this.ip = ip; }
    public void setSuccess(Boolean success) { this.success = success; }
    public void setDetails(String details) { this.details = details; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
