package com.ecommerce.checkoutservice.client;

import com.ecommerce.checkoutservice.dto.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(name = "order-service", path = "/api/orders",
        fallbackFactory = com.ecommerce.checkoutservice.client.fallback.OrderClientFallbackFactory.class)
public interface OrderClient {

    @PostMapping("/create-detailed")
    ResponseEntity<OrderResponse> createDetailedOrder(
            @RequestBody Map<String, Object> orderRequest,
            @RequestHeader(value = "Authorization", required = false) String authHeader);
}
