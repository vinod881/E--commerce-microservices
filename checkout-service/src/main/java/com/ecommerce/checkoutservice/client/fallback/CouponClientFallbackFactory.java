package com.ecommerce.checkoutservice.client.fallback;

import com.ecommerce.checkoutservice.client.CouponClient;
import com.ecommerce.checkoutservice.dto.ApiResponse;
import com.ecommerce.checkoutservice.dto.CouponValidationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CouponClientFallbackFactory implements FallbackFactory<CouponClient> {

    private static final Logger log = LoggerFactory.getLogger(CouponClientFallbackFactory.class);

    @Override
    public CouponClient create(Throwable cause) {
        return new CouponClient() {
            @Override
            public ResponseEntity<ApiResponse<CouponValidationResult>> validateCoupon(Map<String, Object> request) {
                log.warn("CouponClient validateCoupon fallback: {}", cause.getMessage());
                String code = request != null && request.get("code") != null ? request.get("code").toString() : "";
                CouponValidationResult result = new CouponValidationResult();
                result.setValid(false);
                result.setMessage("Coupon service temporarily unreachable");
                result.setCode(code);
                result.setDiscountAmount(0.0);
                return ResponseEntity.ok(ApiResponse.success("Coupon service unavailable, continuing without discount", result));
            }

            @Override
            public ResponseEntity<ApiResponse<Void>> recordCouponUsage(String code) {
                log.warn("CouponClient recordUsage fallback: {}", cause.getMessage());
                return ResponseEntity.ok(ApiResponse.success("Recorded fallback usage", null));
            }
        };
    }
}
