package com.ecommerce.checkoutservice.client.fallback;

import com.ecommerce.checkoutservice.client.CartClient;
import com.ecommerce.checkoutservice.dto.CartResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class CartClientFallbackFactory implements FallbackFactory<CartClient> {

    private static final Logger log = LoggerFactory.getLogger(CartClientFallbackFactory.class);

    @Override
    public CartClient create(Throwable cause) {
        return new CartClient() {
            @Override
            public ResponseEntity<CartResponse> getCart(String xUserId, String authHeader) {
                log.error("CartClient fallback triggered due to: {}", cause.getMessage());
                CartResponse emptyCart = new CartResponse();
                emptyCart.setItems(new ArrayList<>());
                emptyCart.setGrandTotal(0.0);
                emptyCart.setTotalPrice(0.0);
                emptyCart.setTotalItems(0);
                emptyCart.setTotalQuantity(0);
                return ResponseEntity.ok(emptyCart);
            }

            @Override
            public ResponseEntity<Void> clearCart(String xUserId, String authHeader) {
                log.warn("CartClient clearCart fallback triggered: {}", cause.getMessage());
                return ResponseEntity.ok().build();
            }
        };
    }
}
