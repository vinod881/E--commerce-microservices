package com.ecommerce.checkoutservice.client;

import com.ecommerce.checkoutservice.dto.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "cart-service", path = "/api/cart",
        fallbackFactory = com.ecommerce.checkoutservice.client.fallback.CartClientFallbackFactory.class)
public interface CartClient {

    @GetMapping
    ResponseEntity<CartResponse> getCart(
            @RequestHeader(value = "X-User-Id", required = false) String xUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader);

    @DeleteMapping("/clear")
    ResponseEntity<Void> clearCart(
            @RequestHeader(value = "X-User-Id", required = false) String xUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader);
}
