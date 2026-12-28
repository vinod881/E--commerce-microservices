package com.ecommerce.analyticsservice.consumer;

import com.ecommerce.analyticsservice.service.AnalyticsService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AnalyticsEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsEventConsumer.class);

    @Autowired
    private AnalyticsService analyticsService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // Idempotency cache to prevent double-counting metrics
    private final Set<String> processedEvents = Collections.newSetFromMap(new ConcurrentHashMap<>() {
        @Override
        public java.lang.Boolean put(String key, java.lang.Boolean value) {
            if (size() > 10000) clear();
            return super.put(key, value);
        }
    });

    @KafkaListener(topics = "order-created", groupId = "analytics-group")
    public void consumeOrderCreated(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String correlationId = node.path("correlationId").asText(node.path("orderId").asText());
            if (!processedEvents.add("order-" + correlationId)) {
                return;
            }

            String eventType = node.path("eventType").asText("ORDER_CREATED");
            Double amount = node.path("amount").asDouble(0.0);

            if ("ORDER_CREATED".equalsIgnoreCase(eventType) || "ORDER_CONFIRMED".equalsIgnoreCase(eventType)) {
                analyticsService.recordOrderCreated(amount, null);
            } else if ("ORDER_FAILED".equalsIgnoreCase(eventType) || "ORDER_CANCELLED".equalsIgnoreCase(eventType)) {
                analyticsService.recordOrderCancelled(amount);
            }
        } catch (Exception e) {
            log.error("Error processing order-created for analytics: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "payment-success", groupId = "analytics-group")
    public void consumePaymentSuccess(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String txnId = node.path("transactionId").asText();
            if (!processedEvents.add("pay-s-" + txnId)) return;

            Double amount = node.path("amount").asDouble(0.0);
            analyticsService.recordPaymentSuccess(amount);
        } catch (Exception e) {
            log.error("Error processing payment-success for analytics: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "payment-failed", groupId = "analytics-group")
    public void consumePaymentFailed(String payload) {
        try {
            analyticsService.recordPaymentFailure();
        } catch (Exception e) {
            log.error("Error processing payment-failed for analytics: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "coupon-used", groupId = "analytics-group")
    public void consumeCouponUsed(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String code = node.path("couponCode").asText();
            Double discount = node.path("discountAmount").asDouble(0.0);
            analyticsService.recordCouponUsed(code, discount);
        } catch (Exception e) {
            log.error("Error processing coupon-used for analytics: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "inventory-updated", groupId = "analytics-group")
    public void consumeInventoryUpdated(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            Long productId = node.path("productId").asLong();
            Long sellerId = node.path("sellerId").asLong();
            String productName = node.path("productName").asText();
            String eventType = node.path("eventType").asText();

            if ("STOCK_REDUCED".equalsIgnoreCase(eventType)) {
                analyticsService.recordProductSale(productId, productName, 1, 0.0);
                analyticsService.recordSellerSale(sellerId, "Seller #" + sellerId, 0.0);
            }
        } catch (Exception e) {
            log.error("Error processing inventory-updated for analytics: {}", e.getMessage());
        }
    }
}
