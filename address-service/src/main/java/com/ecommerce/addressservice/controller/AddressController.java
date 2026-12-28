package com.ecommerce.addressservice.controller;

import com.ecommerce.addressservice.dto.AddressRequest;
import com.ecommerce.addressservice.dto.AddressResponse;
import com.ecommerce.addressservice.dto.ApiResponse;
import com.ecommerce.addressservice.service.AddressService;
import com.ecommerce.addressservice.util.JwtParser;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Address Management.
 *
 * All endpoints are secured — userId is never taken from request body/path,
 * always extracted from the Authorization (JWT) header.
 */
@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @Autowired
    private JwtParser jwtParser;

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> addAddress(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody AddressRequest request) {

        Long userId = resolveUserId(authHeader);
        AddressResponse response = addressService.addAddress(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Address added successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAllAddresses(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = resolveUserId(authHeader);
        List<AddressResponse> addresses = addressService.getAllAddresses(userId);
        return ResponseEntity.ok(ApiResponse.success("Addresses fetched successfully", addresses));
    }

    @GetMapping("/default")
    public ResponseEntity<ApiResponse<AddressResponse>> getDefaultAddress(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = resolveUserId(authHeader);
        AddressResponse address = addressService.getDefaultAddress(userId);
        return ResponseEntity.ok(ApiResponse.success("Default address fetched successfully", address));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddressById(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {

        Long userId = resolveUserId(authHeader);
        AddressResponse address = addressService.getAddressById(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Address fetched successfully", address));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id,
            @Valid @RequestBody AddressRequest request) {

        Long userId = resolveUserId(authHeader);
        AddressResponse response = addressService.updateAddress(id, userId, request);
        return ResponseEntity.ok(ApiResponse.success("Address updated successfully", response));
    }

    @PutMapping("/{id}/default")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {

        Long userId = resolveUserId(authHeader);
        AddressResponse response = addressService.setDefaultAddress(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Default address updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {

        Long userId = resolveUserId(authHeader);
        addressService.deleteAddress(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Address deleted successfully"));
    }

    private Long resolveUserId(String authHeader) {
        Long userId = jwtParser.extractUserIdFromHeader(authHeader);
        if (userId == null) {
            throw new IllegalArgumentException(
                    "Invalid or missing Authorization token. Please login again.");
        }
        return userId;
    }
}
