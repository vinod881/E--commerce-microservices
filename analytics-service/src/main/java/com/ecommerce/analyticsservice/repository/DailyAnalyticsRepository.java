package com.ecommerce.analyticsservice.repository;

import com.ecommerce.analyticsservice.entity.DailyAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyAnalyticsRepository extends JpaRepository<DailyAnalytics, Long> {

    Optional<DailyAnalytics> findByRecordDate(LocalDate recordDate);

    List<DailyAnalytics> findByRecordDateBetweenOrderByRecordDateAsc(LocalDate startDate, LocalDate endDate);

    @Query("SELECT SUM(d.totalRevenue) FROM DailyAnalytics d")
    Double sumTotalRevenue();

    @Query("SELECT SUM(d.totalOrders) FROM DailyAnalytics d")
    Long sumTotalOrders();

    @Query("SELECT SUM(d.cancelledOrders) FROM DailyAnalytics d")
    Long sumCancelledOrders();
}
