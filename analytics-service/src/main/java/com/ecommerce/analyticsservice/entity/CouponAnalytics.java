package com.ecommerce.analyticsservice.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "coupon_analytics", indexes = {
    @Index(name = "idx_coupon_code", columnList = "couponCode", unique = true)
})
public class CouponAnalytics implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String couponCode;

    private Long usageCount = 0L;

    private Double totalDiscountGiven = 0.0;

    public CouponAnalytics() {}

    public CouponAnalytics(String couponCode) {
        this.couponCode = couponCode;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }

    public Long getUsageCount() { return usageCount != null ? usageCount : 0L; }
    public void setUsageCount(Long usageCount) { this.usageCount = usageCount; }

    public Double getTotalDiscountGiven() { return totalDiscountGiven != null ? totalDiscountGiven : 0.0; }
    public void setTotalDiscountGiven(Double totalDiscountGiven) { this.totalDiscountGiven = totalDiscountGiven; }
}
