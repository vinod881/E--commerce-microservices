package com.ecommerce.orderservice.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public class OrderEvent implements Serializable {

    private String eventType;
    private Long orderId;
    private Long userId;
    private Double amount;
    private String status;
    private String paymentStatus;
    private String customerEmail;
    private Integer itemCount;
    private LocalDateTime timestamp;
    private String correlationId;

    public OrderEvent() {}

    public OrderEvent(String eventType, Long orderId, Long userId, Double amount, String status,
                      String paymentStatus, String customerEmail, Integer itemCount,
                      LocalDateTime timestamp, String correlationId) {
        this.eventType = eventType;
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.status = status;
        this.paymentStatus = paymentStatus;
        this.customerEmail = customerEmail;
        this.itemCount = itemCount;
        this.timestamp = timestamp;
        this.correlationId = correlationId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String eventType;
        private Long orderId;
        private Long userId;
        private Double amount;
        private String status;
        private String paymentStatus;
        private String customerEmail;
        private Integer itemCount;
        private LocalDateTime timestamp;
        private String correlationId;

        public Builder eventType(String eventType) { this.eventType = eventType; return this; }
        public Builder orderId(Long orderId) { this.orderId = orderId; return this; }
        public Builder userId(Long userId) { this.userId = userId; return this; }
        public Builder amount(Double amount) { this.amount = amount; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder paymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; return this; }
        public Builder customerEmail(String customerEmail) { this.customerEmail = customerEmail; return this; }
        public Builder itemCount(Integer itemCount) { this.itemCount = itemCount; return this; }
        public Builder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public Builder correlationId(String correlationId) { this.correlationId = correlationId; return this; }

        public OrderEvent build() {
            return new OrderEvent(eventType, orderId, userId, amount, status,
                    paymentStatus, customerEmail, itemCount, timestamp, correlationId);
        }
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public Integer getItemCount() { return itemCount; }
    public void setItemCount(Integer itemCount) { this.itemCount = itemCount; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}
