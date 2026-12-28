package com.ecommerce.checkoutservice.client.fallback;

import com.ecommerce.checkoutservice.client.OrderClient;
import com.ecommerce.checkoutservice.dto.OrderResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderClientFallbackFactory implements FallbackFactory<OrderClient> {

    private static final Logger log = LoggerFactory.getLogger(OrderClientFallbackFactory.class);

    @Override
    public OrderClient create(Throwable cause) {
        return new OrderClient() {
            @Override
            public ResponseEntity<OrderResponse> createDetailedOrder(Map<String, Object> orderRequest, String authHeader) {
                log.error("OrderClient fallback triggered during order creation: {}", cause.getMessage());
                OrderResponse failedResponse = new OrderResponse();
                failedResponse.setStatus("FAILED");
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(failedResponse);
            }
        };
    }
}
