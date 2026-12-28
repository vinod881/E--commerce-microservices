package com.ecommerce.analyticsservice.controller;

import com.ecommerce.analyticsservice.entity.CouponAnalytics;
import com.ecommerce.analyticsservice.entity.DailyAnalytics;
import com.ecommerce.analyticsservice.entity.ProductSalesAnalytics;
import com.ecommerce.analyticsservice.entity.SellerSalesAnalytics;
import com.ecommerce.analyticsservice.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics & Business Intelligence", description = "Endpoints for platform metrics, revenue trends, top products, and seller insights")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/overview")
    @Operation(summary = "Get Platform Overview", description = "Returns total revenue, order count, AOV, and completion rate")
    public ResponseEntity<Map<String, Object>> getOverview() {
        return ResponseEntity.ok(analyticsService.getOverview());
    }

    @GetMapping("/daily")
    @Operation(summary = "Get Daily Revenue & Order Metrics", description = "Fetches daily breakdown between start and end dates")
    public ResponseEntity<List<DailyAnalytics>> getDailyMetrics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(analyticsService.getDailyMetrics(from, to));
    }

    @GetMapping("/top-products")
    @Operation(summary = "Top Selling Products", description = "Retrieves top products sorted by revenue and units sold")
    public ResponseEntity<List<ProductSalesAnalytics>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopProducts(limit));
    }

    @GetMapping("/top-sellers")
    @Operation(summary = "Top Performing Sellers", description = "Retrieves top sellers ranked by gross revenue generated")
    public ResponseEntity<List<SellerSalesAnalytics>> getTopSellers(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopSellers(limit));
    }

    @GetMapping("/coupons")
    @Operation(summary = "Coupon Performance", description = "Retrieves discount effectiveness and usage frequency by coupon code")
    public ResponseEntity<List<CouponAnalytics>> getCouponMetrics(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getCouponMetrics(limit));
    }
}
