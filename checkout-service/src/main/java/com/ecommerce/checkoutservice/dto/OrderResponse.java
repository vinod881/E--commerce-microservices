package com.ecommerce.checkoutservice.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderResponse {

    private Long id;
    private Long userId;
    private Double amount;
    private Double subtotal;
    private Double gstPercentage;
    private Double cgst;
    private Double sgst;
    private Double igst;
    private Double gstAmount;
    private Double shippingCharge;
    private Double deliveryCharge;
    private String couponCode;
    private Double couponDiscount;
    private String status;
    private String paymentMethod;
    private String paymentStatus;
    private String customerEmail;
    private LocalDateTime orderDate;
    private LocalDateTime expectedDeliveryDate;

    // Shipping Address Snapshot
    private Long shippingAddressId;
    private String shippingFullName;
    private String shippingMobile;
    private String shippingAlternateMobile;
    private String shippingHouseNumber;
    private String shippingStreet;
    private String shippingArea;
    private String shippingLandmark;
    private String shippingCity;
    private String shippingDistrict;
    private String shippingState;
    private String shippingCountry;
    private String shippingPincode;

    private List<OrderItemResponse> items = new ArrayList<>();

    public OrderResponse() {}

    // Getters and Setters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Double getAmount() { return amount; }
    public Double getSubtotal() { return subtotal; }
    public Double getGstPercentage() { return gstPercentage; }
    public Double getCgst() { return cgst; }
    public Double getSgst() { return sgst; }
    public Double getIgst() { return igst; }
    public Double getGstAmount() { return gstAmount; }
    public Double getShippingCharge() { return shippingCharge; }
    public Double getDeliveryCharge() { return deliveryCharge; }
    public String getCouponCode() { return couponCode; }
    public Double getCouponDiscount() { return couponDiscount; }
    public String getStatus() { return status; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getCustomerEmail() { return customerEmail; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public LocalDateTime getExpectedDeliveryDate() { return expectedDeliveryDate; }
    public Long getShippingAddressId() { return shippingAddressId; }
    public String getShippingFullName() { return shippingFullName; }
    public String getShippingMobile() { return shippingMobile; }
    public String getShippingAlternateMobile() { return shippingAlternateMobile; }
    public String getShippingHouseNumber() { return shippingHouseNumber; }
    public String getShippingStreet() { return shippingStreet; }
    public String getShippingArea() { return shippingArea; }
    public String getShippingLandmark() { return shippingLandmark; }
    public String getShippingCity() { return shippingCity; }
    public String getShippingDistrict() { return shippingDistrict; }
    public String getShippingState() { return shippingState; }
    public String getShippingCountry() { return shippingCountry; }
    public String getShippingPincode() { return shippingPincode; }
    public List<OrderItemResponse> getItems() { return items; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
    public void setGstPercentage(Double gstPercentage) { this.gstPercentage = gstPercentage; }
    public void setCgst(Double cgst) { this.cgst = cgst; }
    public void setSgst(Double sgst) { this.sgst = sgst; }
    public void setIgst(Double igst) { this.igst = igst; }
    public void setGstAmount(Double gstAmount) { this.gstAmount = gstAmount; }
    public void setShippingCharge(Double shippingCharge) { this.shippingCharge = shippingCharge; }
    public void setDeliveryCharge(Double deliveryCharge) { this.deliveryCharge = deliveryCharge; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public void setCouponDiscount(Double couponDiscount) { this.couponDiscount = couponDiscount; }
    public void setStatus(String status) { this.status = status; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public void setExpectedDeliveryDate(LocalDateTime expectedDeliveryDate) { this.expectedDeliveryDate = expectedDeliveryDate; }
    public void setShippingAddressId(Long shippingAddressId) { this.shippingAddressId = shippingAddressId; }
    public void setShippingFullName(String shippingFullName) { this.shippingFullName = shippingFullName; }
    public void setShippingMobile(String shippingMobile) { this.shippingMobile = shippingMobile; }
    public void setShippingAlternateMobile(String shippingAlternateMobile) { this.shippingAlternateMobile = shippingAlternateMobile; }
    public void setShippingHouseNumber(String shippingHouseNumber) { this.shippingHouseNumber = shippingHouseNumber; }
    public void setShippingStreet(String shippingStreet) { this.shippingStreet = shippingStreet; }
    public void setShippingArea(String shippingArea) { this.shippingArea = shippingArea; }
    public void setShippingLandmark(String shippingLandmark) { this.shippingLandmark = shippingLandmark; }
    public void setShippingCity(String shippingCity) { this.shippingCity = shippingCity; }
    public void setShippingDistrict(String shippingDistrict) { this.shippingDistrict = shippingDistrict; }
    public void setShippingState(String shippingState) { this.shippingState = shippingState; }
    public void setShippingCountry(String shippingCountry) { this.shippingCountry = shippingCountry; }
    public void setShippingPincode(String shippingPincode) { this.shippingPincode = shippingPincode; }
    public void setItems(List<OrderItemResponse> items) { this.items = items; }
}
