package com.ecommerce.checkoutservice.client.fallback;

import com.ecommerce.checkoutservice.client.AddressClient;
import com.ecommerce.checkoutservice.dto.AddressResponse;
import com.ecommerce.checkoutservice.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class AddressClientFallbackFactory implements FallbackFactory<AddressClient> {

    private static final Logger log = LoggerFactory.getLogger(AddressClientFallbackFactory.class);

    @Override
    public AddressClient create(Throwable cause) {
        return new AddressClient() {
            @Override
            public ResponseEntity<ApiResponse<AddressResponse>> getAddressById(String authHeader, Long id) {
                log.error("AddressClient getAddressById fallback for id {}: {}", id, cause.getMessage());
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(ApiResponse.error("Address service temporarily unavailable: " + cause.getMessage()));
            }

            @Override
            public ResponseEntity<ApiResponse<AddressResponse>> getDefaultAddress(String authHeader) {
                log.error("AddressClient getDefaultAddress fallback: {}", cause.getMessage());
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(ApiResponse.error("Address service temporarily unavailable"));
            }
        };
    }
}
