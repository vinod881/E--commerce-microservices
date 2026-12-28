package com.ecommerce.cartservice.dto;

import java.time.LocalDateTime;

public class CartItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String productCategory;
    private String productImageUrl;
    private Integer availableStock;
    private String approvalStatus;
    private Integer quantity;
    private Double priceAtAddition;
    private Double currentPrice;
    private Boolean priceChanged;
    private Double subtotal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public CartItemResponse() {}

    public CartItemResponse(Long id, Long productId, String productName, String productCategory,
                            String productImageUrl, Integer availableStock, String approvalStatus,
                            Integer quantity, Double priceAtAddition, Double currentPrice,
                            Boolean priceChanged, Double subtotal,
                            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.productCategory = productCategory;
        this.productImageUrl = productImageUrl;
        this.availableStock = availableStock;
        this.approvalStatus = approvalStatus;
        this.quantity = quantity;
        this.priceAtAddition = priceAtAddition;
        this.currentPrice = currentPrice;
        this.priceChanged = priceChanged;
        this.subtotal = subtotal;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public String getProductImageUrl() {
        return productImageUrl;
    }

    public void setProductImageUrl(String productImageUrl) {
        this.productImageUrl = productImageUrl;
    }

    public Integer getAvailableStock() {
        return availableStock;
    }

    public void setAvailableStock(Integer availableStock) {
        this.availableStock = availableStock;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getPriceAtAddition() {
        return priceAtAddition;
    }

    public void setPriceAtAddition(Double priceAtAddition) {
        this.priceAtAddition = priceAtAddition;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Boolean getPriceChanged() {
        return priceChanged;
    }

    public void setPriceChanged(Boolean priceChanged) {
        this.priceChanged = priceChanged;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
