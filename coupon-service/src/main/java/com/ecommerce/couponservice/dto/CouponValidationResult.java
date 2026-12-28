package com.ecommerce.couponservice.dto;

import com.ecommerce.couponservice.entity.DiscountType;

public class CouponValidationResult {

    private boolean valid;
    private String message;
    private String code;
    private DiscountType discountType;
    private Double discountValue;
    private Double discountAmount;
    private Double subtotal;
    private Double finalSubtotal;

    public CouponValidationResult() {}

    public CouponValidationResult(boolean valid, String message, String code,
                                  DiscountType discountType, Double discountValue,
                                  Double discountAmount, Double subtotal, Double finalSubtotal) {
        this.valid = valid;
        this.message = message;
        this.code = code;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.discountAmount = discountAmount;
        this.subtotal = subtotal;
        this.finalSubtotal = finalSubtotal;
    }

    public static CouponValidationResult invalid(String message, String code) {
        return new CouponValidationResult(false, message, code, null, null, 0.0, 0.0, 0.0);
    }

    public boolean isValid() { return valid; }
    public String getMessage() { return message; }
    public String getCode() { return code; }
    public DiscountType getDiscountType() { return discountType; }
    public Double getDiscountValue() { return discountValue; }
    public Double getDiscountAmount() { return discountAmount; }
    public Double getSubtotal() { return subtotal; }
    public Double getFinalSubtotal() { return finalSubtotal; }

    public void setValid(boolean valid) { this.valid = valid; }
    public void setMessage(String message) { this.message = message; }
    public void setCode(String code) { this.code = code; }
    public void setDiscountType(DiscountType discountType) { this.discountType = discountType; }
    public void setDiscountValue(Double discountValue) { this.discountValue = discountValue; }
    public void setDiscountAmount(Double discountAmount) { this.discountAmount = discountAmount; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
    public void setFinalSubtotal(Double finalSubtotal) { this.finalSubtotal = finalSubtotal; }
}
