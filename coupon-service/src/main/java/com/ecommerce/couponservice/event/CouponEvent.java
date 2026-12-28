package com.ecommerce.couponservice.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public class CouponEvent implements Serializable {

    private String eventType;
    private String couponCode;
    private Long userId;
    private Double discountAmount;
    private LocalDateTime timestamp;
    private String correlationId;

    public CouponEvent() {}

    public CouponEvent(String eventType, String couponCode, Long userId, Double discountAmount,
                       LocalDateTime timestamp, String correlationId) {
        this.eventType = eventType;
        this.couponCode = couponCode;
        this.userId = userId;
        this.discountAmount = discountAmount;
        this.timestamp = timestamp;
        this.correlationId = correlationId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String eventType;
        private String couponCode;
        private Long userId;
        private Double discountAmount;
        private LocalDateTime timestamp;
        private String correlationId;

        public Builder eventType(String eventType) { this.eventType = eventType; return this; }
        public Builder couponCode(String couponCode) { this.couponCode = couponCode; return this; }
        public Builder userId(Long userId) { this.userId = userId; return this; }
        public Builder discountAmount(Double discountAmount) { this.discountAmount = discountAmount; return this; }
        public Builder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public Builder correlationId(String correlationId) { this.correlationId = correlationId; return this; }

        public CouponEvent build() {
            return new CouponEvent(eventType, couponCode, userId, discountAmount, timestamp, correlationId);
        }
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(Double discountAmount) { this.discountAmount = discountAmount; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}
