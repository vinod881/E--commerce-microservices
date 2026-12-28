package com.ecommerce.analyticsservice.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "daily_analytics", indexes = {
    @Index(name = "idx_daily_date", columnList = "recordDate", unique = true)
})
public class DailyAnalytics implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate recordDate;

    private Long totalOrders = 0L;

    private Double totalRevenue = 0.0;

    private Long cancelledOrders = 0L;

    private Long successfulPayments = 0L;

    private Long failedPayments = 0L;

    private Double totalDiscountGiven = 0.0;

    private Double averageOrderValue = 0.0;

    public DailyAnalytics() {}

    public DailyAnalytics(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public void recalculateAov() {
        if (totalOrders != null && totalOrders > 0 && totalRevenue != null) {
            this.averageOrderValue = Math.round((totalRevenue / totalOrders) * 100.0) / 100.0;
        } else {
            this.averageOrderValue = 0.0;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public Long getTotalOrders() { return totalOrders != null ? totalOrders : 0L; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }

    public Double getTotalRevenue() { return totalRevenue != null ? totalRevenue : 0.0; }
    public void setTotalRevenue(Double totalRevenue) { this.totalRevenue = totalRevenue; }

    public Long getCancelledOrders() { return cancelledOrders != null ? cancelledOrders : 0L; }
    public void setCancelledOrders(Long cancelledOrders) { this.cancelledOrders = cancelledOrders; }

    public Long getSuccessfulPayments() { return successfulPayments != null ? successfulPayments : 0L; }
    public void setSuccessfulPayments(Long successfulPayments) { this.successfulPayments = successfulPayments; }

    public Long getFailedPayments() { return failedPayments != null ? failedPayments : 0L; }
    public void setFailedPayments(Long failedPayments) { this.failedPayments = failedPayments; }

    public Double getTotalDiscountGiven() { return totalDiscountGiven != null ? totalDiscountGiven : 0.0; }
    public void setTotalDiscountGiven(Double totalDiscountGiven) { this.totalDiscountGiven = totalDiscountGiven; }

    public Double getAverageOrderValue() { return averageOrderValue != null ? averageOrderValue : 0.0; }
    public void setAverageOrderValue(Double averageOrderValue) { this.averageOrderValue = averageOrderValue; }
}
