package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.NotificationClient;
import com.ecommerce.orderservice.client.PaymentClient;
import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.UserClient;
import com.ecommerce.orderservice.dto.DetailedOrderRequest;
import com.ecommerce.orderservice.dto.OrderItemDto;
import com.ecommerce.orderservice.dto.OrderResponseDto;
import com.ecommerce.orderservice.dto.UserDto;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderItem;
import com.ecommerce.orderservice.repository.OrderRepository;
import com.ecommerce.orderservice.util.JwtParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private UserClient userClient;

    @Autowired
    private JwtParser jwtParser;

    @Autowired
    private com.ecommerce.orderservice.event.OrderEventProducer eventProducer;

    /**
     * Legacy placeOrder method maintained for backward compatibility.
     */
    public Order placeOrder(Long userId, Long productId, Integer quantity, Double amount, String authHeader) {
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setAmount(amount);
        order.setSubtotal(amount);
        order.setStatus("PROCESSING");
        
        order = orderRepository.save(order);
        
        try {
            ResponseEntity<String> reduceStockRes = productClient.reduceStock(productId, quantity);
            if (reduceStockRes.getStatusCode() != HttpStatus.OK) {
                order.setStatus("OUT_OF_STOCK");
                return orderRepository.save(order);
            }
        } catch (Exception e) {
            order.setStatus("OUT_OF_STOCK");
            return orderRepository.save(order);
        }

        boolean paymentSuccess = false;
        try {
            ResponseEntity<String> paymentRes = paymentClient.processPayment(order.getId(), amount);
            if ("SUCCESS".equals(paymentRes.getBody())) {
                paymentSuccess = true;
            }
        } catch (Exception ignored) {}

        if (!paymentSuccess) {
            try {
                productClient.restoreStock(productId, quantity);
            } catch (Exception ignored) {}
            order.setStatus("FAILED");
            order = orderRepository.save(order);
            eventProducer.publishOrderFailed(order.getId(), userId, amount, "Payment failed");
            return order;
        }

        order.setStatus("CONFIRMED");
        order = orderRepository.save(order);

        String customerEmail = resolveCustomerEmail(userId, authHeader);
        eventProducer.publishOrderCreated(order.getId(), userId, amount, "CONFIRMED", customerEmail, 1);
        try {
            if (customerEmail != null && !customerEmail.isBlank()) {
                notificationClient.sendNotification(order.getId(),
                        "Order " + order.getId() + " confirmed successfully!",
                        customerEmail,
                        amount);
            }
        } catch (Exception e) {
            log.warn("Notification call failed: {}", e.getMessage());
        }

        return order;
    }

    /**
     * Production Checkout Order Creation:
     * - Saves complete Order breakdown (Subtotal, CGST, SGST, IGST, Shipping, Delivery, Coupon).
     * - Persists full Address Snapshot and Item snapshots.
     * - Reduces inventory for every item.
     * - Compensates and restores inventory if payment fails.
     * - Sends email notification to real customer address.
     */
    @Transactional
    public OrderResponseDto createDetailedOrder(DetailedOrderRequest req, String authHeader) {
        log.info("Creating detailed order for userId: {}, amount: {}", req.getUserId(), req.getAmount());

        Order order = new Order();
        order.setUserId(req.getUserId());
        order.setAmount(req.getAmount());
        order.setSubtotal(req.getSubtotal());
        order.setGstPercentage(req.getGstPercentage());
        order.setCgst(req.getCgst());
        order.setSgst(req.getSgst());
        order.setIgst(req.getIgst());
        order.setGstAmount(req.getGstAmount());
        order.setShippingCharge(req.getShippingCharge());
        order.setDeliveryCharge(req.getDeliveryCharge());
        order.setCouponCode(req.getCouponCode());
        order.setCouponDiscount(req.getCouponDiscount());
        order.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod() : "ONLINE");
        order.setPaymentStatus("SUCCESS");
        order.setStatus("CONFIRMED");
        order.setOrderDate(LocalDateTime.now());
        order.setExpectedDeliveryDate(LocalDateTime.now().plusDays(4));

        // Address Snapshot
        order.setShippingAddressId(req.getShippingAddressId());
        order.setShippingFullName(req.getShippingFullName());
        order.setShippingMobile(req.getShippingMobile());
        order.setShippingAlternateMobile(req.getShippingAlternateMobile());
        order.setShippingHouseNumber(req.getShippingHouseNumber());
        order.setShippingStreet(req.getShippingStreet());
        order.setShippingArea(req.getShippingArea());
        order.setShippingLandmark(req.getShippingLandmark());
        order.setShippingCity(req.getShippingCity());
        order.setShippingDistrict(req.getShippingDistrict());
        order.setShippingState(req.getShippingState());
        order.setShippingCountry(req.getShippingCountry());
        order.setShippingPincode(req.getShippingPincode());

        // Resolve Email
        String customerEmail = resolveCustomerEmail(req.getUserId(), authHeader);
        order.setCustomerEmail(customerEmail);

        // Add Items
        List<OrderItem> savedItems = new ArrayList<>();
        if (req.getItems() != null) {
            for (OrderItemDto itemDto : req.getItems()) {
                OrderItem item = new OrderItem();
                item.setProductId(itemDto.getProductId());
                item.setProductName(itemDto.getProductName());
                item.setProductCategory(itemDto.getProductCategory());
                item.setProductImageUrl(itemDto.getProductImageUrl());
                item.setQuantity(itemDto.getQuantity());
                item.setPrice(itemDto.getPrice());
                item.setSubtotal(itemDto.getSubtotal());
                order.addItem(item);
                savedItems.add(item);
            }
        }

        // Set legacy fields from first item if available
        if (!savedItems.isEmpty()) {
            order.setProductId(savedItems.get(0).getProductId());
            order.setQuantity(savedItems.get(0).getQuantity());
        }

        order = orderRepository.save(order);

        // Inventory Stock Reduction with Rollback list
        List<OrderItem> reducedItems = new ArrayList<>();
        boolean stockError = false;
        for (OrderItem item : savedItems) {
            try {
                ResponseEntity<String> res = productClient.reduceStock(item.getProductId(), item.getQuantity());
                if (!res.getStatusCode().is2xxSuccessful()) {
                    stockError = true;
                    break;
                }
                reducedItems.add(item);
            } catch (Exception e) {
                stockError = true;
                break;
            }
        }

        if (stockError) {
            // Compensate: restore all previously reduced items
            for (OrderItem item : reducedItems) {
                try {
                    productClient.restoreStock(item.getProductId(), item.getQuantity());
                } catch (Exception ignored) {}
            }
            order.setStatus("OUT_OF_STOCK");
            orderRepository.save(order);
            throw new IllegalStateException("Failed to reserve product inventory during checkout.");
        }

        // Process Payment (Dummy gateway)
        boolean paymentSuccess = false;
        try {
            ResponseEntity<String> payRes = paymentClient.processPayment(order.getId(), order.getAmount());
            if ("SUCCESS".equalsIgnoreCase(payRes.getBody())) {
                paymentSuccess = true;
            }
        } catch (Exception ignored) {}

        if (!paymentSuccess) {
            // Compensate inventory
            for (OrderItem item : reducedItems) {
                try {
                    productClient.restoreStock(item.getProductId(), item.getQuantity());
                } catch (Exception ignored) {}
            }
            order.setStatus("FAILED");
            order.setPaymentStatus("FAILED");
            orderRepository.save(order);
            eventProducer.publishOrderFailed(order.getId(), order.getUserId(), order.getAmount(), "Payment failed during detailed checkout");
            throw new IllegalStateException("Payment processing failed. Inventory restored.");
        }

        // Publish Order Created Event via Kafka for asynchronous processing (audit, metrics, analytics)
        eventProducer.publishOrderCreated(order.getId(), order.getUserId(), order.getAmount(),
                order.getStatus(), customerEmail, savedItems.size());

        // Send Email Confirmation
        try {
            if (customerEmail != null && !customerEmail.isBlank()) {
                notificationClient.sendNotification(
                        order.getId(),
                        String.format("Order #%d confirmed! Amount: ₹%.2f. Delivery expected by %s",
                                order.getId(), order.getAmount(), order.getExpectedDeliveryDate().toLocalDate()),
                        customerEmail,
                        order.getAmount());
                log.info("Order confirmation email triggered for order {} to {}", order.getId(), customerEmail);
            }
        } catch (Exception e) {
            log.warn("Notification call failed for order {}: {}", order.getId(), e.getMessage());
        }

        return toDto(order);
    }

    public OrderResponseDto toDto(Order order) {
        OrderResponseDto dto = new OrderResponseDto();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setAmount(order.getAmount());
        dto.setSubtotal(order.getSubtotal());
        dto.setGstPercentage(order.getGstPercentage());
        dto.setCgst(order.getCgst());
        dto.setSgst(order.getSgst());
        dto.setIgst(order.getIgst());
        dto.setGstAmount(order.getGstAmount());
        dto.setShippingCharge(order.getShippingCharge());
        dto.setDeliveryCharge(order.getDeliveryCharge());
        dto.setCouponCode(order.getCouponCode());
        dto.setCouponDiscount(order.getCouponDiscount());
        dto.setStatus(order.getStatus());
        dto.setPaymentMethod(order.getPaymentMethod());
        dto.setPaymentStatus(order.getPaymentStatus());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setOrderDate(order.getOrderDate());
        dto.setExpectedDeliveryDate(order.getExpectedDeliveryDate());

        // Address Snapshot
        dto.setShippingAddressId(order.getShippingAddressId());
        dto.setShippingFullName(order.getShippingFullName());
        dto.setShippingMobile(order.getShippingMobile());
        dto.setShippingAlternateMobile(order.getShippingAlternateMobile());
        dto.setShippingHouseNumber(order.getShippingHouseNumber());
        dto.setShippingStreet(order.getShippingStreet());
        dto.setShippingArea(order.getShippingArea());
        dto.setShippingLandmark(order.getShippingLandmark());
        dto.setShippingCity(order.getShippingCity());
        dto.setShippingDistrict(order.getShippingDistrict());
        dto.setShippingState(order.getShippingState());
        dto.setShippingCountry(order.getShippingCountry());
        dto.setShippingPincode(order.getShippingPincode());

        List<OrderItemDto> itemDtos = new ArrayList<>();
        if (order.getItems() != null) {
            for (OrderItem oi : order.getItems()) {
                OrderItemDto idto = new OrderItemDto();
                idto.setId(oi.getId());
                idto.setProductId(oi.getProductId());
                idto.setProductName(oi.getProductName());
                idto.setProductCategory(oi.getProductCategory());
                idto.setProductImageUrl(oi.getProductImageUrl());
                idto.setQuantity(oi.getQuantity());
                idto.setPrice(oi.getPrice());
                idto.setSubtotal(oi.getSubtotal());
                itemDtos.add(idto);
            }
        }
        dto.setItems(itemDtos);

        return dto;
    }

    private String resolveCustomerEmail(Long userId, String authHeader) {
        String emailFromToken = jwtParser.extractEmailFromHeader(authHeader);
        if (emailFromToken != null && !emailFromToken.isBlank()) {
            return emailFromToken;
        }

        if (userId != null) {
            try {
                ResponseEntity<UserDto> userResponse = userClient.getUserById(userId);
                if (userResponse.getStatusCode().is2xxSuccessful() && userResponse.getBody() != null) {
                    return userResponse.getBody().getEmail();
                }
            } catch (Exception e) {
                log.warn("UserClient lookup failed: {}", e.getMessage());
            }
        }
        return null;
    }
}
