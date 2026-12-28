package com.ecommerce.checkoutservice.dto;

import java.util.ArrayList;
import java.util.List;

public class CheckoutSummaryResponse {

    private Long userId;
    private Long addressId;
    private AddressResponse shippingAddress;
    private Integer totalItems;
    private Integer totalQuantity;
    private Double subtotal;

    // GST Breakdown
    private Double gstPercentage;
    private Double cgst;
    private Double sgst;
    private Double igst;
    private Double gstAmount;

    // Shipping & Delivery
    private Double shippingCharge;
    private String shippingMessage;
    private Double deliveryCharge;
    private String deliveryZone;

    // Coupon
    private String couponCode;
    private Double couponDiscount;
    private String couponMessage;

    // Final
    private Double payableAmount;
    private String estimatedDeliveryDate;

    // Price change alert flags
    private Boolean anyPriceChanged = false;
    private List<String> priceChangeAlerts = new ArrayList<>();

    // Items summary
    private List<CheckoutItemSummary> items = new ArrayList<>();

    public CheckoutSummaryResponse() {}

    // Getters and Setters
    public Long getUserId() { return userId; }
    public Long getAddressId() { return addressId; }
    public AddressResponse getShippingAddress() { return shippingAddress; }
    public Integer getTotalItems() { return totalItems; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public Double getSubtotal() { return subtotal; }
    public Double getGstPercentage() { return gstPercentage; }
    public Double getCgst() { return cgst; }
    public Double getSgst() { return sgst; }
    public Double getIgst() { return igst; }
    public Double getGstAmount() { return gstAmount; }
    public Double getShippingCharge() { return shippingCharge; }
    public String getShippingMessage() { return shippingMessage; }
    public Double getDeliveryCharge() { return deliveryCharge; }
    public String getDeliveryZone() { return deliveryZone; }
    public String getCouponCode() { return couponCode; }
    public Double getCouponDiscount() { return couponDiscount; }
    public String getCouponMessage() { return couponMessage; }
    public Double getPayableAmount() { return payableAmount; }
    public String getEstimatedDeliveryDate() { return estimatedDeliveryDate; }
    public Boolean getAnyPriceChanged() { return anyPriceChanged; }
    public List<String> getPriceChangeAlerts() { return priceChangeAlerts; }
    public List<CheckoutItemSummary> getItems() { return items; }

    public void setUserId(Long userId) { this.userId = userId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }
    public void setShippingAddress(AddressResponse shippingAddress) { this.shippingAddress = shippingAddress; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }
    public void setTotalQuantity(Integer totalQuantity) { this.totalQuantity = totalQuantity; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
    public void setGstPercentage(Double gstPercentage) { this.gstPercentage = gstPercentage; }
    public void setCgst(Double cgst) { this.cgst = cgst; }
    public void setSgst(Double sgst) { this.sgst = sgst; }
    public void setIgst(Double igst) { this.igst = igst; }
    public void setGstAmount(Double gstAmount) { this.gstAmount = gstAmount; }
    public void setShippingCharge(Double shippingCharge) { this.shippingCharge = shippingCharge; }
    public void setShippingMessage(String shippingMessage) { this.shippingMessage = shippingMessage; }
    public void setDeliveryCharge(Double deliveryCharge) { this.deliveryCharge = deliveryCharge; }
    public void setDeliveryZone(String deliveryZone) { this.deliveryZone = deliveryZone; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public void setCouponDiscount(Double couponDiscount) { this.couponDiscount = couponDiscount; }
    public void setCouponMessage(String couponMessage) { this.couponMessage = couponMessage; }
    public void setPayableAmount(Double payableAmount) { this.payableAmount = payableAmount; }
    public void setEstimatedDeliveryDate(String estimatedDeliveryDate) { this.estimatedDeliveryDate = estimatedDeliveryDate; }
    public void setAnyPriceChanged(Boolean anyPriceChanged) { this.anyPriceChanged = anyPriceChanged; }
    public void setPriceChangeAlerts(List<String> priceChangeAlerts) { this.priceChangeAlerts = priceChangeAlerts; }
    public void setItems(List<CheckoutItemSummary> items) { this.items = items; }
}
