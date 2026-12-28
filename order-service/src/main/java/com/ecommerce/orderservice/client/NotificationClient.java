package com.ecommerce.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "notification-service", path = "/api/notify")
public interface NotificationClient {
    
    @PostMapping
    ResponseEntity<String> sendNotification(@RequestParam("orderId") Long orderId,
                                            @RequestParam("message") String message,
                                            @RequestParam(value = "customerEmail", required = false) String customerEmail,
                                            @RequestParam(value = "amount", required = false) Double amount);
}
