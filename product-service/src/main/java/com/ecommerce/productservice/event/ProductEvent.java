package com.ecommerce.productservice.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ProductEvent implements Serializable {

    private String eventType;
    private Long productId;
    private Long sellerId;
    private String productName;
    private Integer stockQuantity;
    private String approvalStatus;
    private String reason;
    private LocalDateTime timestamp;
    private String correlationId;

    public ProductEvent() {}

    public ProductEvent(String eventType, Long productId, Long sellerId, String productName,
                        Integer stockQuantity, String approvalStatus, String reason,
                        LocalDateTime timestamp, String correlationId) {
        this.eventType = eventType;
        this.productId = productId;
        this.sellerId = sellerId;
        this.productName = productName;
        this.stockQuantity = stockQuantity;
        this.approvalStatus = approvalStatus;
        this.reason = reason;
        this.timestamp = timestamp;
        this.correlationId = correlationId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String eventType;
        private Long productId;
        private Long sellerId;
        private String productName;
        private Integer stockQuantity;
        private String approvalStatus;
        private String reason;
        private LocalDateTime timestamp;
        private String correlationId;

        public Builder eventType(String eventType) { this.eventType = eventType; return this; }
        public Builder productId(Long productId) { this.productId = productId; return this; }
        public Builder sellerId(Long sellerId) { this.sellerId = sellerId; return this; }
        public Builder productName(String productName) { this.productName = productName; return this; }
        public Builder stockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; return this; }
        public Builder approvalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public Builder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public Builder correlationId(String correlationId) { this.correlationId = correlationId; return this; }

        public ProductEvent build() {
            return new ProductEvent(eventType, productId, sellerId, productName,
                    stockQuantity, approvalStatus, reason, timestamp, correlationId);
        }
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}
