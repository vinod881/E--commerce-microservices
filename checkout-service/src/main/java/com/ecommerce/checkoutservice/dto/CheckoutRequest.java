package com.ecommerce.checkoutservice.dto;

import jakarta.validation.constraints.NotNull;

public class CheckoutRequest {

    @NotNull(message = "Shipping address ID is required")
    private Long addressId;

    private String couponCode;

    private String paymentMethod = "ONLINE"; // ONLINE, COD, CARD, UPI

    public CheckoutRequest() {}

    public Long getAddressId() { return addressId; }
    public String getCouponCode() { return couponCode; }
    public String getPaymentMethod() { return paymentMethod; }

    public void setAddressId(Long addressId) { this.addressId = addressId; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}
