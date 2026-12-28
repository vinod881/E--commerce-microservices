package com.ecommerce.analyticsservice.repository;

import com.ecommerce.analyticsservice.entity.ProductSalesAnalytics;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductSalesAnalyticsRepository extends JpaRepository<ProductSalesAnalytics, Long> {

    Optional<ProductSalesAnalytics> findByProductId(Long productId);

    List<ProductSalesAnalytics> findAllByOrderByTotalRevenueDesc(Pageable pageable);

    List<ProductSalesAnalytics> findAllByOrderByTotalUnitsSoldDesc(Pageable pageable);
}
