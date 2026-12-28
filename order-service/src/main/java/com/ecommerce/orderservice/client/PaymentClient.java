package com.ecommerce.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "payment-service", path = "/api/payments")
public interface PaymentClient {
    
    @PostMapping
    ResponseEntity<String> processPayment(@RequestParam("orderId") Long orderId, @RequestParam("amount") Double amount);
}
