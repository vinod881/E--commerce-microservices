package com.ecommerce.couponservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CouponApplyRequest {

    @NotBlank(message = "Coupon code is required")
    private String code;

    @NotNull(message = "Order subtotal is required")
    @Positive(message = "Subtotal must be greater than 0")
    private Double subtotal;

    public CouponApplyRequest() {}

    public CouponApplyRequest(String code, Double subtotal) {
        this.code = code;
        this.subtotal = subtotal;
    }

    public String getCode() { return code; }
    public Double getSubtotal() { return subtotal; }

    public void setCode(String code) { this.code = code; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
}
