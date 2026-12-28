package com.ecommerce.analyticsservice.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "product_sales_analytics", indexes = {
    @Index(name = "idx_ps_product_id", columnList = "productId", unique = true),
    @Index(name = "idx_ps_revenue", columnList = "totalRevenue")
})
public class ProductSalesAnalytics implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long productId;

    private String productName;

    private Long totalUnitsSold = 0L;

    private Double totalRevenue = 0.0;

    public ProductSalesAnalytics() {}

    public ProductSalesAnalytics(Long productId, String productName) {
        this.productId = productId;
        this.productName = productName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Long getTotalUnitsSold() { return totalUnitsSold != null ? totalUnitsSold : 0L; }
    public void setTotalUnitsSold(Long totalUnitsSold) { this.totalUnitsSold = totalUnitsSold; }

    public Double getTotalRevenue() { return totalRevenue != null ? totalRevenue : 0.0; }
    public void setTotalRevenue(Double totalRevenue) { this.totalRevenue = totalRevenue; }
}
