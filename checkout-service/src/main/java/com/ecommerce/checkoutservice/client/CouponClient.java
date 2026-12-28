package com.ecommerce.checkoutservice.client;

import com.ecommerce.checkoutservice.dto.ApiResponse;
import com.ecommerce.checkoutservice.dto.CouponValidationResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "coupon-service", path = "/api/coupons",
        fallbackFactory = com.ecommerce.checkoutservice.client.fallback.CouponClientFallbackFactory.class)
public interface CouponClient {

    @PostMapping("/validate")
    ResponseEntity<ApiResponse<CouponValidationResult>> validateCoupon(
            @RequestBody Map<String, Object> request);

    @PostMapping("/record-usage")
    ResponseEntity<ApiResponse<Void>> recordCouponUsage(
            @RequestParam("code") String code);
}
