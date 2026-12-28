package com.ecommerce.checkoutservice.dto;

public class CheckoutItemSummary {

    private Long productId;
    private String productName;
    private String productCategory;
    private String productImageUrl;
    private Integer quantity;
    private Double oldPrice;
    private Double currentPrice;
    private Double priceDifference;
    private String priceStatus; // UNCHANGED, INCREASED, DROPPED
    private Integer availableStock;
    private Boolean inStock;
    private Double subtotal;

    public CheckoutItemSummary() {}

    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductCategory() { return productCategory; }
    public String getProductImageUrl() { return productImageUrl; }
    public Integer getQuantity() { return quantity; }
    public Double getOldPrice() { return oldPrice; }
    public Double getCurrentPrice() { return currentPrice; }
    public Double getPriceDifference() { return priceDifference; }
    public String getPriceStatus() { return priceStatus; }
    public Integer getAvailableStock() { return availableStock; }
    public Boolean getInStock() { return inStock; }
    public Double getSubtotal() { return subtotal; }

    public void setProductId(Long productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setProductCategory(String productCategory) { this.productCategory = productCategory; }
    public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setOldPrice(Double oldPrice) { this.oldPrice = oldPrice; }
    public void setCurrentPrice(Double currentPrice) { this.currentPrice = currentPrice; }
    public void setPriceDifference(Double priceDifference) { this.priceDifference = priceDifference; }
    public void setPriceStatus(String priceStatus) { this.priceStatus = priceStatus; }
    public void setAvailableStock(Integer availableStock) { this.availableStock = availableStock; }
    public void setInStock(Boolean inStock) { this.inStock = inStock; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
}
