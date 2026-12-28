package com.ecommerce.couponservice.service;

import com.ecommerce.couponservice.dto.CouponApplyRequest;
import com.ecommerce.couponservice.dto.CouponResponse;
import com.ecommerce.couponservice.dto.CouponValidationResult;
import com.ecommerce.couponservice.entity.Coupon;
import com.ecommerce.couponservice.entity.DiscountType;
import com.ecommerce.couponservice.repository.CouponRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CouponService {

    private static final Logger log = LoggerFactory.getLogger(CouponService.class);

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private com.ecommerce.couponservice.event.CouponEventProducer eventProducer;

    @PostConstruct
    public void seedInitialCoupons() {
        if (couponRepository.count() == 0) {
            log.info("Seeding initial production coupons...");

            Coupon welcome10 = new Coupon();
            welcome10.setCode("WELCOME10");
            welcome10.setDescription("Get 10% OFF up to ₹200 on orders above ₹499");
            welcome10.setDiscountType(DiscountType.PERCENTAGE);
            welcome10.setDiscountValue(10.0);
            welcome10.setMinimumOrder(499.0);
            welcome10.setMaximumDiscount(200.0);
            welcome10.setExpiryDate(LocalDateTime.now().plusMonths(6));
            welcome10.setUsageLimit(10000);
            welcome10.setUsedCount(0);
            welcome10.setActive(true);
            couponRepository.save(welcome10);

            Coupon firstOrder = new Coupon();
            firstOrder.setCode("FIRSTORDER");
            firstOrder.setDescription("Get 15% OFF up to ₹300 on first purchase above ₹299");
            firstOrder.setDiscountType(DiscountType.PERCENTAGE);
            firstOrder.setDiscountValue(15.0);
            firstOrder.setMinimumOrder(299.0);
            firstOrder.setMaximumDiscount(300.0);
            firstOrder.setExpiryDate(LocalDateTime.now().plusMonths(6));
            firstOrder.setUsageLimit(5000);
            firstOrder.setUsedCount(0);
            firstOrder.setActive(true);
            couponRepository.save(firstOrder);

            Coupon freeShip = new Coupon();
            freeShip.setCode("FREESHIP");
            freeShip.setDescription("Instant ₹80 discount to cover standard shipping");
            freeShip.setDiscountType(DiscountType.FIXED);
            freeShip.setDiscountValue(80.0);
            freeShip.setMinimumOrder(399.0);
            freeShip.setMaximumDiscount(80.0);
            freeShip.setExpiryDate(LocalDateTime.now().plusMonths(12));
            freeShip.setUsageLimit(20000);
            freeShip.setUsedCount(0);
            freeShip.setActive(true);
            couponRepository.save(freeShip);

            Coupon flat100 = new Coupon();
            flat100.setCode("FLAT100");
            flat100.setDescription("Flat ₹100 OFF on orders above ₹999");
            flat100.setDiscountType(DiscountType.FIXED);
            flat100.setDiscountValue(100.0);
            flat100.setMinimumOrder(999.0);
            flat100.setMaximumDiscount(100.0);
            flat100.setExpiryDate(LocalDateTime.now().plusMonths(6));
            flat100.setUsageLimit(5000);
            flat100.setUsedCount(0);
            flat100.setActive(true);
            couponRepository.save(flat100);

            log.info("Standard coupons seeded: WELCOME10, FIRSTORDER, FREESHIP, FLAT100");
        }
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> getActiveCoupons() {
        return couponRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CouponValidationResult validateAndCalculate(CouponApplyRequest request) {
        String code = request.getCode().trim().toUpperCase();
        Double subtotal = request.getSubtotal();

        Coupon coupon = couponRepository.findByCodeIgnoreCaseAndActiveTrue(code)
                .orElse(null);

        if (coupon == null) {
            return CouponValidationResult.invalid("Invalid or expired coupon code: " + code, code);
        }

        if (Boolean.FALSE.equals(coupon.getActive())) {
            return CouponValidationResult.invalid("Coupon " + code + " is currently inactive", code);
        }

        if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDateTime.now())) {
            return CouponValidationResult.invalid("Coupon " + code + " has expired", code);
        }

        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            return CouponValidationResult.invalid("Coupon " + code + " usage limit reached", code);
        }

        if (subtotal < coupon.getMinimumOrder()) {
            return CouponValidationResult.invalid(
                    String.format("Minimum order of ₹%.2f required to apply %s (Current: ₹%.2f)",
                            coupon.getMinimumOrder(), code, subtotal),
                    code
            );
        }

        double discount = 0.0;
        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = (subtotal * coupon.getDiscountValue()) / 100.0;
            if (coupon.getMaximumDiscount() != null && discount > coupon.getMaximumDiscount()) {
                discount = coupon.getMaximumDiscount();
            }
        } else if (coupon.getDiscountType() == DiscountType.FIXED) {
            discount = coupon.getDiscountValue();
        }

        discount = Math.min(discount, subtotal);
        discount = Math.round(discount * 100.0) / 100.0;
        double finalSubtotal = Math.round((subtotal - discount) * 100.0) / 100.0;

        return new CouponValidationResult(
                true,
                "Coupon " + code + " applied successfully!",
                code,
                coupon.getDiscountType(),
                coupon.getDiscountValue(),
                discount,
                subtotal,
                finalSubtotal
        );
    }

    @Transactional
    public boolean recordUsage(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }
        int updated = couponRepository.incrementUsedCountIfAvailable(code.trim().toUpperCase());
        if (updated > 0) {
            log.info("Recorded atomic usage for coupon {}.", code);
            eventProducer.publishCouponUsed(code.trim().toUpperCase(), null, 0.0);
            return true;
        }
        log.warn("Coupon {} reached its usage limit or is no longer active", code);
        return false;
    }

    private CouponResponse toResponse(Coupon coupon) {
        CouponResponse res = new CouponResponse();
        res.setId(coupon.getId());
        res.setCode(coupon.getCode());
        res.setDescription(coupon.getDescription());
        res.setDiscountType(coupon.getDiscountType());
        res.setDiscountValue(coupon.getDiscountValue());
        res.setMinimumOrder(coupon.getMinimumOrder());
        res.setMaximumDiscount(coupon.getMaximumDiscount());
        res.setExpiryDate(coupon.getExpiryDate());
        res.setUsageLimit(coupon.getUsageLimit());
        res.setUsedCount(coupon.getUsedCount());
        res.setActive(coupon.getActive());
        return res;
    }
}
