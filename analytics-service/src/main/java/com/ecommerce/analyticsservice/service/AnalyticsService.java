package com.ecommerce.analyticsservice.service;

import com.ecommerce.analyticsservice.entity.CouponAnalytics;
import com.ecommerce.analyticsservice.entity.DailyAnalytics;
import com.ecommerce.analyticsservice.entity.ProductSalesAnalytics;
import com.ecommerce.analyticsservice.entity.SellerSalesAnalytics;
import com.ecommerce.analyticsservice.repository.CouponAnalyticsRepository;
import com.ecommerce.analyticsservice.repository.DailyAnalyticsRepository;
import com.ecommerce.analyticsservice.repository.ProductSalesAnalyticsRepository;
import com.ecommerce.analyticsservice.repository.SellerSalesAnalyticsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class AnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsService.class);

    @Autowired
    private DailyAnalyticsRepository dailyAnalyticsRepository;

    @Autowired
    private ProductSalesAnalyticsRepository productSalesRepository;

    @Autowired
    private SellerSalesAnalyticsRepository sellerSalesRepository;

    @Autowired
    private CouponAnalyticsRepository couponAnalyticsRepository;

    @Transactional
    public void recordOrderCreated(Double amount, Double discount) {
        LocalDate today = LocalDate.now();
        DailyAnalytics daily = dailyAnalyticsRepository.findByRecordDate(today)
                .orElseGet(() -> new DailyAnalytics(today));

        daily.setTotalOrders(daily.getTotalOrders() + 1);
        daily.setTotalRevenue(daily.getTotalRevenue() + (amount != null ? amount : 0.0));
        if (discount != null) {
            daily.setTotalDiscountGiven(daily.getTotalDiscountGiven() + discount);
        }
        daily.recalculateAov();
        dailyAnalyticsRepository.save(daily);
        log.info("Analytics updated for order creation: date={}, totalRevenue={}", today, daily.getTotalRevenue());
    }

    @Transactional
    public void recordPaymentSuccess(Double amount) {
        LocalDate today = LocalDate.now();
        DailyAnalytics daily = dailyAnalyticsRepository.findByRecordDate(today)
                .orElseGet(() -> new DailyAnalytics(today));

        daily.setSuccessfulPayments(daily.getSuccessfulPayments() + 1);
        dailyAnalyticsRepository.save(daily);
    }

    @Transactional
    public void recordPaymentFailure() {
        LocalDate today = LocalDate.now();
        DailyAnalytics daily = dailyAnalyticsRepository.findByRecordDate(today)
                .orElseGet(() -> new DailyAnalytics(today));

        daily.setFailedPayments(daily.getFailedPayments() + 1);
        dailyAnalyticsRepository.save(daily);
    }

    @Transactional
    public void recordOrderCancelled(Double amount) {
        LocalDate today = LocalDate.now();
        DailyAnalytics daily = dailyAnalyticsRepository.findByRecordDate(today)
                .orElseGet(() -> new DailyAnalytics(today));

        daily.setCancelledOrders(daily.getCancelledOrders() + 1);
        if (amount != null) {
            daily.setTotalRevenue(Math.max(0.0, daily.getTotalRevenue() - amount));
            daily.recalculateAov();
        }
        dailyAnalyticsRepository.save(daily);
    }

    @Transactional
    public void recordProductSale(Long productId, String productName, Integer units, Double revenue) {
        if (productId == null) return;
        ProductSalesAnalytics ps = productSalesRepository.findByProductId(productId)
                .orElseGet(() -> new ProductSalesAnalytics(productId, productName));

        if (productName != null && !productName.isBlank()) {
            ps.setProductName(productName);
        }
        ps.setTotalUnitsSold(ps.getTotalUnitsSold() + (units != null ? units : 1));
        ps.setTotalRevenue(ps.getTotalRevenue() + (revenue != null ? revenue : 0.0));
        productSalesRepository.save(ps);
    }

    @Transactional
    public void recordSellerSale(Long sellerId, String sellerName, Double revenue) {
        if (sellerId == null) return;
        SellerSalesAnalytics ss = sellerSalesRepository.findBySellerId(sellerId)
                .orElseGet(() -> new SellerSalesAnalytics(sellerId, sellerName));

        if (sellerName != null && !sellerName.isBlank()) {
            ss.setSellerName(sellerName);
        }
        ss.setTotalOrders(ss.getTotalOrders() + 1);
        ss.setTotalRevenue(ss.getTotalRevenue() + (revenue != null ? revenue : 0.0));
        sellerSalesRepository.save(ss);
    }

    @Transactional
    public void recordCouponUsed(String couponCode, Double discount) {
        if (couponCode == null || couponCode.isBlank()) return;
        CouponAnalytics ca = couponAnalyticsRepository.findByCouponCode(couponCode.trim().toUpperCase())
                .orElseGet(() -> new CouponAnalytics(couponCode.trim().toUpperCase()));

        ca.setUsageCount(ca.getUsageCount() + 1);
        ca.setTotalDiscountGiven(ca.getTotalDiscountGiven() + (discount != null ? discount : 0.0));
        couponAnalyticsRepository.save(ca);
    }

    // ─── Query Endpoints ──────────────────────────────────────────────────────

    public Map<String, Object> getOverview() {
        Double totalRev = dailyAnalyticsRepository.sumTotalRevenue();
        Long totalOrders = dailyAnalyticsRepository.sumTotalOrders();
        Long cancelledOrders = dailyAnalyticsRepository.sumCancelledOrders();

        double rev = totalRev != null ? totalRev : 0.0;
        long orders = totalOrders != null ? totalOrders : 0L;
        long cancelled = cancelledOrders != null ? cancelledOrders : 0L;
        double aov = orders > 0 ? Math.round((rev / orders) * 100.0) / 100.0 : 0.0;

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalRevenue", rev);
        overview.put("totalOrders", orders);
        overview.put("cancelledOrders", cancelled);
        overview.put("averageOrderValue", aov);
        overview.put("completionRate", orders > 0 ? Math.round(((double)(orders - cancelled) / orders * 100.0) * 10.0) / 10.0 : 100.0);
        return overview;
    }

    public List<DailyAnalytics> getDailyMetrics(LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();
        return dailyAnalyticsRepository.findByRecordDateBetweenOrderByRecordDateAsc(start, end);
    }

    public List<ProductSalesAnalytics> getTopProducts(int limit) {
        return productSalesRepository.findAllByOrderByTotalRevenueDesc(PageRequest.of(0, Math.min(limit, 100)));
    }

    public List<SellerSalesAnalytics> getTopSellers(int limit) {
        return sellerSalesRepository.findAllByOrderByTotalRevenueDesc(PageRequest.of(0, Math.min(limit, 100)));
    }

    public List<CouponAnalytics> getCouponMetrics(int limit) {
        return couponAnalyticsRepository.findAllByOrderByUsageCountDesc(PageRequest.of(0, Math.min(limit, 100)));
    }
}
