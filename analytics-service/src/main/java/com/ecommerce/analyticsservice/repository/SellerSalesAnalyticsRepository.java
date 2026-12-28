package com.ecommerce.analyticsservice.repository;

import com.ecommerce.analyticsservice.entity.SellerSalesAnalytics;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SellerSalesAnalyticsRepository extends JpaRepository<SellerSalesAnalytics, Long> {

    Optional<SellerSalesAnalytics> findBySellerId(Long sellerId);

    List<SellerSalesAnalytics> findAllByOrderByTotalRevenueDesc(Pageable pageable);
}
