package com.ecommerce.checkoutservice.dto;

public class OrderItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private String productCategory;
    private String productImageUrl;
    private Integer quantity;
    private Double price;
    private Double subtotal;

    public OrderItemResponse() {}

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductCategory() { return productCategory; }
    public String getProductImageUrl() { return productImageUrl; }
    public Integer getQuantity() { return quantity; }
    public Double getPrice() { return price; }
    public Double getSubtotal() { return subtotal; }

    public void setId(Long id) { this.id = id; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setProductCategory(String productCategory) { this.productCategory = productCategory; }
    public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setPrice(Double price) { this.price = price; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
}
