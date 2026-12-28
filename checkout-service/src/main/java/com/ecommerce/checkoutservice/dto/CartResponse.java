package com.ecommerce.checkoutservice.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CartResponse {

    private Long id;
    private Long userId;
    private Integer totalItems;
    private Integer totalQuantity;
    private Double totalPrice;
    private Double grandTotal;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CartItemResponse> items = new ArrayList<>();

    public CartResponse() {}

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Integer getTotalItems() { return totalItems; }
    public Integer getTotalQuantity() { return totalQuantity; }
    public Double getTotalPrice() { return totalPrice; }
    public Double getGrandTotal() { return grandTotal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<CartItemResponse> getItems() { return items; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setTotalItems(Integer totalItems) { this.totalItems = totalItems; }
    public void setTotalQuantity(Integer totalQuantity) { this.totalQuantity = totalQuantity; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }
    public void setGrandTotal(Double grandTotal) { this.grandTotal = grandTotal; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setItems(List<CartItemResponse> items) { this.items = items; }
}
