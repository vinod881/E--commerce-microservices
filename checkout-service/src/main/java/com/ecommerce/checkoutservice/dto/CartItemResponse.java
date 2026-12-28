package com.ecommerce.checkoutservice.dto;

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

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductCategory() { return productCategory; }
    public String getProductImageUrl() { return productImageUrl; }
    public Integer getAvailableStock() { return availableStock; }
    public String getApprovalStatus() { return approvalStatus; }
    public Integer getQuantity() { return quantity; }
    public Double getPriceAtAddition() { return priceAtAddition; }
    public Double getCurrentPrice() { return currentPrice; }
    public Boolean getPriceChanged() { return priceChanged; }
    public Double getSubtotal() { return subtotal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setProductCategory(String productCategory) { this.productCategory = productCategory; }
    public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }
    public void setAvailableStock(Integer availableStock) { this.availableStock = availableStock; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setPriceAtAddition(Double priceAtAddition) { this.priceAtAddition = priceAtAddition; }
    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }
    public void setPriceChanged(Boolean priceChanged) { this.priceChanged = priceChanged; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
