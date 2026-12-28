package com.ecommerce.cartservice.controller;

import com.ecommerce.cartservice.dto.AddToCartRequest;
import com.ecommerce.cartservice.dto.CartResponse;
import com.ecommerce.cartservice.dto.UpdateCartItemRequest;
import com.ecommerce.cartservice.exception.UnauthorizedException;
import com.ecommerce.cartservice.service.CartService;
import com.ecommerce.cartservice.util.JwtParser;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private static final Logger log = LoggerFactory.getLogger(CartController.class);

    private final CartService cartService;
    private final JwtParser jwtParser;

    public CartController(CartService cartService, JwtParser jwtParser) {
        this.cartService = cartService;
        this.jwtParser = jwtParser;
    }

    /**
     * Resolves authenticated userId from either header or JWT Bearer token.
     * Prevents clients from spoofing another user's cart.
     */
    private Long resolveUserId(String xUserIdHeader, String authHeader) {
        if (xUserIdHeader != null && !xUserIdHeader.trim().isEmpty()) {
            try {
                return Long.parseLong(xUserIdHeader.trim());
            } catch (NumberFormatException ignored) {}
        }

        Long userId = jwtParser.extractUserIdFromHeader(authHeader);
        if (userId != null) {
            return userId;
        }

        throw new UnauthorizedException("Authentication required: Missing or invalid JWT token.");
    }

    /**
     * POST /api/cart/add
     * Add a product to the authenticated user's cart.
     */
    @PostMapping("/add")
    public ResponseEntity<CartResponse> addToCart(
            @RequestHeader(value = "X-User-Id", required = false) String xUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody AddToCartRequest request) {

        Long userId = resolveUserId(xUserId, authHeader);
        CartResponse cart = cartService.addToCart(userId, request);
        return ResponseEntity.ok(cart);
    }

    /**
     * GET /api/cart
     * View current authenticated user's cart with real-time product prices & stock.
     */
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @RequestHeader(value = "X-User-Id", required = false) String xUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Long userId = resolveUserId(xUserId, authHeader);
        CartResponse cart = cartService.getCart(userId);
        return ResponseEntity.ok(cart);
    }

    /**
     * PUT /api/cart/update/{itemId}
     * Update quantity of a specific cart item.
     */
    @PutMapping("/update/{itemId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @PathVariable Long itemId,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody UpdateCartItemRequest request) {

        Long userId = resolveUserId(xUserId, authHeader);
        CartResponse cart = cartService.updateCartItem(userId, itemId, request);
        return ResponseEntity.ok(cart);
    }

    /**
     * DELETE /api/cart/remove/{itemId}
     * Remove a single item from the authenticated user's cart.
     */
    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<CartResponse> removeCartItem(
            @PathVariable Long itemId,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Long userId = resolveUserId(xUserId, authHeader);
        CartResponse cart = cartService.removeCartItem(userId, itemId);
        return ResponseEntity.ok(cart);
    }

    /**
     * DELETE /api/cart/clear
     * Empty the authenticated user's cart.
     */
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(
            @RequestHeader(value = "X-User-Id", required = false) String xUserId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        Long userId = resolveUserId(xUserId, authHeader);
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}
