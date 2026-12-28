package com.ecommerce.couponservice.controller;

import com.ecommerce.couponservice.dto.ApiResponse;
import com.ecommerce.couponservice.dto.CouponApplyRequest;
import com.ecommerce.couponservice.dto.CouponResponse;
import com.ecommerce.couponservice.dto.CouponValidationResult;
import com.ecommerce.couponservice.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    @Autowired
    private CouponService couponService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CouponResponse>>> getAvailableCoupons() {
        List<CouponResponse> coupons = couponService.getActiveCoupons();
        return ResponseEntity.ok(ApiResponse.success("Available coupons fetched successfully", coupons));
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<CouponValidationResult>> validateCoupon(
            @Valid @RequestBody CouponApplyRequest request) {
        CouponValidationResult result = couponService.validateAndCalculate(request);
        if (!result.isValid()) {
            return ResponseEntity.badRequest().body(ApiResponse.error(result.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.success(result.getMessage(), result));
    }

    @PostMapping("/record-usage")
    public ResponseEntity<ApiResponse<Void>> recordCouponUsage(@RequestParam("code") String code) {
        boolean ok = couponService.recordUsage(code);
        if (!ok) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Unable to record usage for coupon: " + code));
        }
        return ResponseEntity.ok(ApiResponse.success("Coupon usage tracked"));
    }
}
