package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.dto.DetailedOrderRequest;
import com.ecommerce.orderservice.dto.OrderResponseDto;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.repository.OrderRepository;
import com.ecommerce.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @PostMapping
    public ResponseEntity<Order> placeOrder(
            @RequestBody Order requestOrder,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        Order placedOrder = orderService.placeOrder(
            requestOrder.getUserId(),
            requestOrder.getProductId(),
            requestOrder.getQuantity(),
            requestOrder.getAmount(),
            authHeader
        );
        return ResponseEntity.ok(placedOrder);
    }

    /**
     * Endpoint used by Checkout Service to create complete detailed orders with address snapshot and items.
     */
    @PostMapping("/create-detailed")
    public ResponseEntity<OrderResponseDto> createDetailedOrder(
            @RequestBody DetailedOrderRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        OrderResponseDto dto = orderService.createDetailedOrder(request, authHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(order -> ResponseEntity.ok(orderService.toDto(order)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(orderRepository.findByUserId(userId));
    }
}
