package com.ecommerce.checkoutservice.controller;

import com.ecommerce.checkoutservice.dto.*;
import com.ecommerce.checkoutservice.service.CheckoutService;
import com.ecommerce.checkoutservice.util.JwtParser;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    @Autowired
    private CheckoutService checkoutService;

    @Autowired
    private JwtParser jwtParser;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<CheckoutSummaryResponse>> getCheckoutSummary(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam(value = "addressId", required = false) Long addressId,
            @RequestParam(value = "couponCode", required = false) String couponCode) {

        Long userId = resolveUserId(authHeader);
        CheckoutSummaryResponse summary = checkoutService.calculateSummary(userId, addressId, couponCode, authHeader);
        return ResponseEntity.ok(ApiResponse.success("Checkout summary calculated successfully", summary));
    }

    @PostMapping("/place-order")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CheckoutRequest request) {

        Long userId = resolveUserId(authHeader);
        OrderResponse order = checkoutService.placeOrder(userId, request, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully!", order));
    }

    private Long resolveUserId(String authHeader) {
        Long userId = jwtParser.extractUserIdFromHeader(authHeader);
        if (userId == null) {
            throw new IllegalArgumentException("Authentication required. Missing or invalid Bearer token.");
        }
        return userId;
    }
}
