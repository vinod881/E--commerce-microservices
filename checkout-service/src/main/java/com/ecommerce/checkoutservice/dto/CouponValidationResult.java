package com.ecommerce.checkoutservice.dto;

public class CouponValidationResult {

    private boolean valid;
    private String message;
    private String code;
    private String discountType;
    private Double discountValue;
    private Double discountAmount;
    private Double subtotal;
    private Double finalSubtotal;

    public CouponValidationResult() {}

    public boolean isValid() { return valid; }
    public String getMessage() { return message; }
    public String getCode() { return code; }
    public String getDiscountType() { return discountType; }
    public Double getDiscountValue() { return discountValue; }
    public Double getDiscountAmount() { return discountAmount; }
    public Double getSubtotal() { return subtotal; }
    public Double getFinalSubtotal() { return finalSubtotal; }

    public void setValid(boolean valid) { this.valid = valid; }
    public void setMessage(String message) { this.message = message; }
    public void setCode(String code) { this.code = code; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }
    public void setDiscountValue(Double discountValue) { this.discountValue = discountValue; }
    public void setDiscountAmount(Double discountAmount) { this.discountAmount = discountAmount; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
    public void setFinalSubtotal(Double finalSubtotal) { this.finalSubtotal = finalSubtotal; }
}
