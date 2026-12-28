package com.ecommerce.paymentservice.event;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PaymentEvent implements Serializable {

    private String eventType;
    private Long paymentId;
    private Long orderId;
    private Double amount;
    private String status;
    private String transactionId;
    private String customerEmail;
    private String reason;
    private LocalDateTime timestamp;
    private String correlationId;

    public PaymentEvent() {}

    public PaymentEvent(String eventType, Long paymentId, Long orderId, Double amount, String status,
                        String transactionId, String customerEmail, String reason,
                        LocalDateTime timestamp, String correlationId) {
        this.eventType = eventType;
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.status = status;
        this.transactionId = transactionId;
        this.customerEmail = customerEmail;
        this.reason = reason;
        this.timestamp = timestamp;
        this.correlationId = correlationId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String eventType;
        private Long paymentId;
        private Long orderId;
        private Double amount;
        private String status;
        private String transactionId;
        private String customerEmail;
        private String reason;
        private LocalDateTime timestamp;
        private String correlationId;

        public Builder eventType(String eventType) { this.eventType = eventType; return this; }
        public Builder paymentId(Long paymentId) { this.paymentId = paymentId; return this; }
        public Builder orderId(Long orderId) { this.orderId = orderId; return this; }
        public Builder amount(Double amount) { this.amount = amount; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder transactionId(String transactionId) { this.transactionId = transactionId; return this; }
        public Builder customerEmail(String customerEmail) { this.customerEmail = customerEmail; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public Builder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public Builder correlationId(String correlationId) { this.correlationId = correlationId; return this; }

        public PaymentEvent build() {
            return new PaymentEvent(eventType, paymentId, orderId, amount, status,
                    transactionId, customerEmail, reason, timestamp, correlationId);
        }
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}
