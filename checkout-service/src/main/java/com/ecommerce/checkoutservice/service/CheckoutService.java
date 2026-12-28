package com.ecommerce.checkoutservice.service;

import com.ecommerce.checkoutservice.client.AddressClient;
import com.ecommerce.checkoutservice.client.CartClient;
import com.ecommerce.checkoutservice.client.CouponClient;
import com.ecommerce.checkoutservice.client.OrderClient;
import com.ecommerce.checkoutservice.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class CheckoutService {

    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    @Autowired
    private CartClient cartClient;

    @Autowired
    private AddressClient addressClient;

    @Autowired
    private CouponClient couponClient;

    @Autowired
    private OrderClient orderClient;

    @Autowired
    private com.ecommerce.checkoutservice.util.RedisDistributedLock redisDistributedLock;

    @Autowired
    private com.ecommerce.checkoutservice.util.RateLimiterService rateLimiterService;

    // Tax configuration
    @Value("${checkout.tax.default-gst-rate:18.0}")
    private Double defaultGstRate;

    @Value("${checkout.tax.intra-state.cgst-rate:9.0}")
    private Double cgstRate;

    @Value("${checkout.tax.intra-state.sgst-rate:9.0}")
    private Double sgstRate;

    @Value("${checkout.tax.inter-state.igst-rate:18.0}")
    private Double igstRate;

    // Shipping rules
    @Value("${checkout.shipping.free-shipping-threshold:999.0}")
    private Double freeShippingThreshold;

    @Value("${checkout.shipping.standard-charge:80.0}")
    private Double standardShippingCharge;

    @Value("${checkout.shipping.fragile-extra-charge:50.0}")
    private Double fragileExtraCharge;

    @Value("${checkout.shipping.heavy-extra-charge:100.0}")
    private Double heavyExtraCharge;

    // Delivery rules
    @Value("${checkout.delivery.local-charge:40.0}")
    private Double localDeliveryCharge;

    @Value("${checkout.delivery.same-state-charge:70.0}")
    private Double sameStateDeliveryCharge;

    @Value("${checkout.delivery.other-state-charge:120.0}")
    private Double otherStateDeliveryCharge;

    @Value("${checkout.origin-state:Maharashtra}")
    private String originState;

    /**
     * Pre-checkout Order Summary Calculation:
     * - Fetches live cart and rechecks latest product prices & stock.
     * - Computes item-level differences (Price increased, price dropped, out-of-stock).
     * - Applies GST (CGST+SGST or IGST depending on destination state).
     * - Computes dynamic shipping and distance/zone-based delivery charges.
     * - Evaluates coupon eligibility and discount.
     * - Projects estimated delivery date.
     */
    public CheckoutSummaryResponse calculateSummary(Long userId, Long addressId, String couponCode, String authHeader) {
        log.info("Calculating checkout summary for userId: {}, addressId: {}, coupon: {}", userId, addressId, couponCode);

        // 1. Fetch Cart
        CartResponse cart = fetchCart(userId, authHeader);
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty. Please add items before checking out.");
        }

        // 2. Fetch Shipping Address
        AddressResponse address = fetchAddress(addressId, authHeader);

        // 3. Process Cart Items and check stock / price changes
        List<CheckoutItemSummary> itemSummaries = new ArrayList<>();
        List<String> priceAlerts = new ArrayList<>();
        boolean anyPriceChanged = false;
        double subtotal = 0.0;
        int totalQuantity = 0;
        boolean hasFragile = false;
        boolean hasHeavy = false;

        for (CartItemResponse item : cart.getItems()) {
            CheckoutItemSummary summary = new CheckoutItemSummary();
            summary.setProductId(item.getProductId());
            summary.setProductName(item.getProductName());
            summary.setProductCategory(item.getProductCategory());
            summary.setProductImageUrl(item.getProductImageUrl());
            summary.setQuantity(item.getQuantity());

            double oldPrice = item.getPriceAtAddition() != null ? item.getPriceAtAddition() : item.getCurrentPrice();
            double currentPrice = item.getCurrentPrice() != null ? item.getCurrentPrice() : oldPrice;
            summary.setOldPrice(oldPrice);
            summary.setCurrentPrice(currentPrice);

            double diff = Math.round((currentPrice - oldPrice) * 100.0) / 100.0;
            summary.setPriceDifference(diff);

            if (diff > 0.01) {
                summary.setPriceStatus("INCREASED");
                anyPriceChanged = true;
                priceAlerts.add(String.format("Price of '%s' increased from ₹%.2f to ₹%.2f", item.getProductName(), oldPrice, currentPrice));
            } else if (diff < -0.01) {
                summary.setPriceStatus("DROPPED");
                anyPriceChanged = true;
                priceAlerts.add(String.format("Price of '%s' dropped from ₹%.2f to ₹%.2f! You saved ₹%.2f per unit.", item.getProductName(), oldPrice, currentPrice, Math.abs(diff)));
            } else {
                summary.setPriceStatus("UNCHANGED");
            }

            int availableStock = item.getAvailableStock() != null ? item.getAvailableStock() : 0;
            summary.setAvailableStock(availableStock);
            summary.setInStock(availableStock >= item.getQuantity());

            double lineSubtotal = Math.round(currentPrice * item.getQuantity() * 100.0) / 100.0;
            summary.setSubtotal(lineSubtotal);

            // Check category for special shipping handling
            if (item.getProductCategory() != null) {
                String cat = item.getProductCategory().toLowerCase();
                if (cat.contains("glass") || cat.contains("fragile") || cat.contains("ceramic") || cat.contains("crockery")) {
                    hasFragile = true;
                }
                if (cat.contains("furniture") || cat.contains("heavy") || cat.contains("appliance") || cat.contains("gym")) {
                    hasHeavy = true;
                }
            }

            subtotal += lineSubtotal;
            totalQuantity += item.getQuantity();
            itemSummaries.add(summary);
        }

        subtotal = Math.round(subtotal * 100.0) / 100.0;

        // 4. GST Calculation (intra-state vs inter-state)
        boolean isIntraState = address != null && originState.equalsIgnoreCase(address.getState());
        double cgst = 0.0;
        double sgst = 0.0;
        double igst = 0.0;

        if (isIntraState) {
            cgst = Math.round((subtotal * cgstRate / 100.0) * 100.0) / 100.0;
            sgst = Math.round((subtotal * sgstRate / 100.0) * 100.0) / 100.0;
        } else {
            igst = Math.round((subtotal * igstRate / 100.0) * 100.0) / 100.0;
        }
        double totalGst = Math.round((cgst + sgst + igst) * 100.0) / 100.0;

        // 5. Shipping Charges
        double shipping = 0.0;
        String shippingMsg;
        if (subtotal >= freeShippingThreshold) {
            shipping = 0.0;
            shippingMsg = "FREE Shipping (Orders above ₹" + freeShippingThreshold.intValue() + ")";
        } else {
            shipping = standardShippingCharge;
            shippingMsg = "Standard Shipping: ₹" + standardShippingCharge;
        }

        if (hasFragile) {
            shipping += fragileExtraCharge;
            shippingMsg += " + ₹" + fragileExtraCharge.intValue() + " (Fragile handling)";
        }
        if (hasHeavy) {
            shipping += heavyExtraCharge;
            shippingMsg += " + ₹" + heavyExtraCharge.intValue() + " (Heavy item handling)";
        }
        shipping = Math.round(shipping * 100.0) / 100.0;

        // 6. Delivery Charge (City / State / Zone)
        double delivery = otherStateDeliveryCharge;
        String deliveryZone = "Other State";
        if (address != null) {
            if ("Pune".equalsIgnoreCase(address.getCity()) || "Mumbai".equalsIgnoreCase(address.getCity())) {
                delivery = localDeliveryCharge;
                deliveryZone = "Local Express (" + address.getCity() + ")";
            } else if (originState.equalsIgnoreCase(address.getState())) {
                delivery = sameStateDeliveryCharge;
                deliveryZone = "Same State (" + address.getState() + ")";
            }
        }
        delivery = Math.round(delivery * 100.0) / 100.0;

        // 7. Coupon Discount
        double couponDiscount = 0.0;
        String couponMsg = null;
        if (couponCode != null && !couponCode.trim().isEmpty()) {
            try {
                Map<String, Object> req = new HashMap<>();
                req.put("code", couponCode.trim());
                req.put("subtotal", subtotal);
                ResponseEntity<ApiResponse<CouponValidationResult>> couponRes = couponClient.validateCoupon(req);
                if (couponRes.getStatusCode().is2xxSuccessful() && couponRes.getBody() != null && couponRes.getBody().isSuccess()) {
                    CouponValidationResult res = couponRes.getBody().getData();
                    couponDiscount = res.getDiscountAmount();
                    couponMsg = res.getMessage();
                } else if (couponRes.getBody() != null) {
                    couponMsg = couponRes.getBody().getMessage();
                }
            } catch (Exception e) {
                log.warn("Coupon validation failed: {}", e.getMessage());
                couponMsg = "Unable to apply coupon: " + couponCode;
            }
        }

        // 8. Payable Amount Formula: Subtotal + GST + Shipping + Delivery - Coupon Discount
        double payableAmount = Math.max(0.0, Math.round((subtotal + totalGst + shipping + delivery - couponDiscount) * 100.0) / 100.0);

        // 9. Delivery Estimation (3 to 7 days based on zone)
        int deliveryDays = isIntraState ? 3 : 5;
        LocalDate estimatedDate = LocalDate.now().plusDays(deliveryDays);
        String formattedDeliveryDate = estimatedDate.format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));

        // Build response
        CheckoutSummaryResponse response = new CheckoutSummaryResponse();
        response.setUserId(userId);
        response.setAddressId(addressId);
        response.setShippingAddress(address);
        response.setTotalItems(itemSummaries.size());
        response.setTotalQuantity(totalQuantity);
        response.setSubtotal(subtotal);
        response.setGstPercentage(defaultGstRate);
        response.setCgst(cgst);
        response.setSgst(sgst);
        response.setIgst(igst);
        response.setGstAmount(totalGst);
        response.setShippingCharge(shipping);
        response.setShippingMessage(shippingMsg);
        response.setDeliveryCharge(delivery);
        response.setDeliveryZone(deliveryZone);
        response.setCouponCode(couponCode);
        response.setCouponDiscount(couponDiscount);
        response.setCouponMessage(couponMsg);
        response.setPayableAmount(payableAmount);
        response.setEstimatedDeliveryDate(formattedDeliveryDate);
        response.setAnyPriceChanged(anyPriceChanged);
        response.setPriceChangeAlerts(priceAlerts);
        response.setItems(itemSummaries);

        return response;
    }

    /**
     * Executes the complete checkout workflow:
     * 1. Re-validates summary, prices, and stock.
     * 2. Rejects if any product is out of stock.
     * 3. Creates immutable order in order-service with full address snapshot & items.
     * 4. Tracks coupon usage in coupon-service.
     * 5. Automatically clears cart in cart-service upon successful placement.
     */
    public OrderResponse placeOrder(Long userId, CheckoutRequest request, String authHeader) {
        log.info("Processing checkout for userId: {}, addressId: {}", userId, request.getAddressId());

        // 0. API Rate Limiting (max 5 checkout attempts per minute per user)
        if (!rateLimiterService.isAllowed("checkout:" + userId, 5, 60)) {
            throw new IllegalStateException("Too many checkout requests. Please wait a minute before retrying.");
        }

        // 1. Redis Distributed Lock to prevent duplicate concurrent checkouts
        String lockKey = "lock:checkout:" + userId;
        String lockVal = java.util.UUID.randomUUID().toString();
        boolean acquired = redisDistributedLock.acquireLock(lockKey, lockVal, java.time.Duration.ofSeconds(30));
        if (!acquired) {
            throw new IllegalStateException("Another checkout is currently in progress for your account. Please wait.");
        }

        try {
            // Step 1: Re-calculate and validate
            CheckoutSummaryResponse summary = calculateSummary(userId, request.getAddressId(), request.getCouponCode(), authHeader);

        // Step 2: Validate live inventory
        for (CheckoutItemSummary item : summary.getItems()) {
            if (!Boolean.TRUE.equals(item.getInStock())) {
                throw new IllegalStateException(String.format("Product '%s' is out of stock (Requested: %d, Available: %d). Please adjust your cart.",
                        item.getProductName(), item.getQuantity(), item.getAvailableStock()));
            }
        }

        // Validate Shipping Address
        if (summary.getShippingAddress() == null) {
            throw new IllegalArgumentException("Valid shipping address is required to place an order. Please select or add an address.");
        }

        // Step 3: Prepare Detailed Order Creation Request
        Map<String, Object> orderMap = new HashMap<>();
        orderMap.put("userId", userId);
        orderMap.put("amount", summary.getPayableAmount());
        orderMap.put("subtotal", summary.getSubtotal());
        orderMap.put("gstPercentage", summary.getGstPercentage());
        orderMap.put("cgst", summary.getCgst());
        orderMap.put("sgst", summary.getSgst());
        orderMap.put("igst", summary.getIgst());
        orderMap.put("gstAmount", summary.getGstAmount());
        orderMap.put("shippingCharge", summary.getShippingCharge());
        orderMap.put("deliveryCharge", summary.getDeliveryCharge());
        orderMap.put("couponCode", summary.getCouponCode());
        orderMap.put("couponDiscount", summary.getCouponDiscount());
        orderMap.put("paymentMethod", request.getPaymentMethod() != null ? request.getPaymentMethod() : "ONLINE");

        // Address Snapshot
        AddressResponse addr = summary.getShippingAddress();
        if (addr != null) {
            orderMap.put("shippingAddressId", addr.getId());
            orderMap.put("shippingFullName", addr.getFullName());
            orderMap.put("shippingMobile", addr.getMobile());
            orderMap.put("shippingAlternateMobile", addr.getAlternateMobile());
            orderMap.put("shippingHouseNumber", addr.getHouseNumber());
            orderMap.put("shippingStreet", addr.getStreet());
            orderMap.put("shippingArea", addr.getArea());
            orderMap.put("shippingLandmark", addr.getLandmark());
            orderMap.put("shippingCity", addr.getCity());
            orderMap.put("shippingDistrict", addr.getDistrict());
            orderMap.put("shippingState", addr.getState());
            orderMap.put("shippingCountry", addr.getCountry());
            orderMap.put("shippingPincode", addr.getPincode());
        }

        // Item Snapshots
        List<Map<String, Object>> itemsList = new ArrayList<>();
        for (CheckoutItemSummary item : summary.getItems()) {
            Map<String, Object> im = new HashMap<>();
            im.put("productId", item.getProductId());
            im.put("productName", item.getProductName());
            im.put("productCategory", item.getProductCategory());
            im.put("productImageUrl", item.getProductImageUrl());
            im.put("quantity", item.getQuantity());
            im.put("price", item.getCurrentPrice());
            im.put("subtotal", item.getSubtotal());
            itemsList.add(im);
        }
        orderMap.put("items", itemsList);

        // Step 4: Call Order Service via Feign
        ResponseEntity<OrderResponse> orderResponse = orderClient.createDetailedOrder(orderMap, authHeader);
        if (!orderResponse.getStatusCode().is2xxSuccessful() || orderResponse.getBody() == null) {
            throw new RuntimeException("Order creation failed in Order Service.");
        }

        OrderResponse placedOrder = orderResponse.getBody();

        // Step 5: Record Coupon Usage
        if (summary.getCouponCode() != null && !summary.getCouponCode().isBlank() && summary.getCouponDiscount() > 0) {
            try {
                couponClient.recordCouponUsage(summary.getCouponCode().trim());
                log.info("Coupon {} usage recorded successfully.", summary.getCouponCode());
            } catch (Exception e) {
                log.warn("Failed to record coupon usage: {}", e.getMessage());
            }
        }

        // Step 6: Clear user cart automatically upon successful order placement
        try {
            cartClient.clearCart(String.valueOf(userId), authHeader);
            log.info("Cart automatically cleared for userId {}", userId);
        } catch (Exception e) {
            log.warn("Failed to clear cart for userId {}: {}", userId, e.getMessage());
        }

        return placedOrder;
        } finally {
            redisDistributedLock.releaseLock(lockKey, lockVal);
        }
    }

    private CartResponse fetchCart(Long userId, String authHeader) {
        try {
            ResponseEntity<CartResponse> res = cartClient.getCart(String.valueOf(userId), authHeader);
            if (res.getStatusCode().is2xxSuccessful()) {
                return res.getBody();
            }
        } catch (Exception e) {
            log.error("Failed to fetch cart for userId {}: {}", userId, e.getMessage());
        }
        return null;
    }

    private AddressResponse fetchAddress(Long addressId, String authHeader) {
        try {
            if (addressId != null) {
                ResponseEntity<ApiResponse<AddressResponse>> res = addressClient.getAddressById(authHeader, addressId);
                if (res.getStatusCode().is2xxSuccessful() && res.getBody() != null) {
                    return res.getBody().getData();
                }
            } else {
                ResponseEntity<ApiResponse<AddressResponse>> res = addressClient.getDefaultAddress(authHeader);
                if (res.getStatusCode().is2xxSuccessful() && res.getBody() != null) {
                    return res.getBody().getData();
                }
            }
        } catch (Exception e) {
            log.warn("Failed to fetch address {}: {}", addressId, e.getMessage());
        }
        return null;
    }
}
