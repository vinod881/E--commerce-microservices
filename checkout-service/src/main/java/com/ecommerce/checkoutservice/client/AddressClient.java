package com.ecommerce.checkoutservice.client;

import com.ecommerce.checkoutservice.dto.AddressResponse;
import com.ecommerce.checkoutservice.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "address-service", path = "/api/addresses",
        fallbackFactory = com.ecommerce.checkoutservice.client.fallback.AddressClientFallbackFactory.class)
public interface AddressClient {

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<AddressResponse>> getAddressById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable("id") Long id);

    @GetMapping("/default")
    ResponseEntity<ApiResponse<AddressResponse>> getDefaultAddress(
            @RequestHeader("Authorization") String authHeader);
}
