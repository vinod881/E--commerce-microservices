package com.ecommerce.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", path = "/api/products")
public interface ProductClient {
    
    @PutMapping("/{id}/reduce-stock")
    ResponseEntity<String> reduceStock(@PathVariable("id") Long id, @RequestParam("qty") int qty);

    @PutMapping("/{id}/restore-stock")
    ResponseEntity<String> restoreStock(@PathVariable("id") Long id, @RequestParam("qty") int qty);
}
