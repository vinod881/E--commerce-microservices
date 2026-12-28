package com.ecommerce.analyticsservice.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "seller_sales_analytics", indexes = {
    @Index(name = "idx_seller_id", columnList = "sellerId", unique = true),
    @Index(name = "idx_seller_revenue", columnList = "totalRevenue")
})
public class SellerSalesAnalytics implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long sellerId;

    private String sellerName;

    private Long totalOrders = 0L;

    private Double totalRevenue = 0.0;

    public SellerSalesAnalytics() {}

    public SellerSalesAnalytics(Long sellerId, String sellerName) {
        this.sellerId = sellerId;
        this.sellerName = sellerName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public Long getTotalOrders() { return totalOrders != null ? totalOrders : 0L; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }

    public Double getTotalRevenue() { return totalRevenue != null ? totalRevenue : 0.0; }
    public void setTotalRevenue(Double totalRevenue) { this.totalRevenue = totalRevenue; }
}
