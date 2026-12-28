package com.ecommerce.cartservice.service;

import com.ecommerce.cartservice.client.ProductClient;
import com.ecommerce.cartservice.dto.*;
import com.ecommerce.cartservice.entity.Cart;
import com.ecommerce.cartservice.entity.CartItem;
import com.ecommerce.cartservice.exception.BadRequestException;
import com.ecommerce.cartservice.exception.ResourceNotFoundException;
import com.ecommerce.cartservice.repository.CartItemRepository;
import com.ecommerce.cartservice.repository.CartRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductClient productClient;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductClient productClient) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productClient = productClient;
    }

    /**
     * Retrieves or initializes an active cart for the user.
     */
    @Transactional
    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("Creating new cart for user {}", userId);
                    Cart cart = new Cart();
                    cart.setUserId(userId);
                    cart.setItems(new ArrayList<>());
                    return cartRepository.save(cart);
                });
    }

    /**
     * Add product to cart with strict validation against product-service.
     */
    @Transactional
    public CartResponse addToCart(Long userId, AddToCartRequest request) {
        Long productId = request.getProductId();
        int requestedQuantity = request.getQuantity();

        // 1. Fetch & Validate product from product-service
        ProductDto product = fetchProductOrThrow(productId);

        // 2. Check approval status
        if (!"APPROVED".equalsIgnoreCase(product.getApprovalStatus())) {
            throw new BadRequestException("Product is not available for purchase (Status: " + product.getApprovalStatus() + ")");
        }

        // 3. Check existing item in user's cart
        Cart cart = getOrCreateCart(userId);
        Optional<CartItem> existingItemOpt = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        int newTotalQuantity = requestedQuantity;
        if (existingItemOpt.isPresent()) {
            newTotalQuantity += existingItemOpt.get().getQuantity();
        }

        // 4. Validate stock availability
        if (product.getStockQuantity() == null || product.getStockQuantity() < newTotalQuantity) {
            throw new BadRequestException("Insufficient stock for product '" + product.getName() + "'. Available: " 
                    + (product.getStockQuantity() != null ? product.getStockQuantity() : 0) 
                    + ", Requested in total: " + newTotalQuantity);
        }

        // 5. Read current price and save item
        Double currentPrice = product.getPrice();
        if (currentPrice == null) {
            throw new BadRequestException("Product price is not configured.");
        }

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            existingItem.setQuantity(newTotalQuantity);
            // Updating to latest price when incrementing quantity
            existingItem.setPriceAtAddition(currentPrice);
            existingItem.calculateSubtotal();
            cartItemRepository.save(existingItem);
            log.info("Updated item {} in cart {}: qty={}", existingItem.getId(), cart.getId(), newTotalQuantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProductId(productId);
            newItem.setQuantity(requestedQuantity);
            newItem.setPriceAtAddition(currentPrice);
            newItem.calculateSubtotal();
            cart.getItems().add(newItem);
            cartItemRepository.save(newItem);
            log.info("Added new item {} to cart {}: qty={}", productId, cart.getId(), requestedQuantity);
        }

        cartRepository.save(cart);
        return getCartResponse(userId);
    }

    /**
     * View current user's cart with live hydration from product-service.
     */
    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        return getCartResponse(userId);
    }

    /**
     * Update quantity of a specific item in the user's cart.
     */
    @Transactional
    public CartResponse updateCartItem(Long userId, Long itemId, UpdateCartItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId + " in your cart"));

        int newQuantity = request.getQuantity();

        // Validate product and stock
        ProductDto product = fetchProductOrThrow(cartItem.getProductId());
        if (!"APPROVED".equalsIgnoreCase(product.getApprovalStatus())) {
            throw new BadRequestException("Product is no longer available (Status: " + product.getApprovalStatus() + ")");
        }

        if (product.getStockQuantity() == null || product.getStockQuantity() < newQuantity) {
            throw new BadRequestException("Insufficient stock for product '" + product.getName() + "'. Available: " 
                    + (product.getStockQuantity() != null ? product.getStockQuantity() : 0) 
                    + ", Requested: " + newQuantity);
        }

        cartItem.setQuantity(newQuantity);
        if (product.getPrice() != null) {
            cartItem.setPriceAtAddition(product.getPrice());
        }
        cartItem.calculateSubtotal();
        cartItemRepository.save(cartItem);

        log.info("Updated cart item {} to quantity {}", itemId, newQuantity);
        return getCartResponse(userId);
    }

    /**
     * Remove single item from cart.
     */
    @Transactional
    public CartResponse removeCartItem(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId + " in your cart"));

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);
        cartRepository.save(cart);

        log.info("Removed cart item {} from cart {}", itemId, cart.getId());
        return getCartResponse(userId);
    }

    /**
     * Clear all items in the authenticated user's cart.
     */
    @Transactional
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("Cleared cart for user {}", userId);
    }

    // ─── Private Helper Methods ──────────────────────────────────────────────

    private ProductDto fetchProductOrThrow(Long productId) {
        try {
            ResponseEntity<ProductDto> response = productClient.getProductById(productId);
            if (response == null || response.getBody() == null) {
                throw new ResourceNotFoundException("Product not found with id: " + productId);
            }
            return response.getBody();
        } catch (feign.FeignException.NotFound e) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        } catch (Exception e) {
            log.error("Error communicating with product-service for productId {}: {}", productId, e.getMessage());
            throw new BadRequestException("Unable to verify product details from product-service: " + e.getMessage());
        }
    }

    private CartResponse getCartResponse(Long userId) {
        Cart cart = getOrCreateCart(userId);
        List<CartItemResponse> itemResponses = new ArrayList<>();
        double totalPrice = 0.0;
        int totalQuantity = 0;
        int totalItems = cart.getItems() != null ? cart.getItems().size() : 0;

        if (cart.getItems() != null) {
            for (CartItem item : cart.getItems()) {
                Double livePrice = null;
                String productName = null;
                String category = null;
                String imageUrl = null;
                Integer availableStock = null;
                String approvalStatus = null;

                try {
                    ResponseEntity<ProductDto> resp = productClient.getProductById(item.getProductId());
                    if (resp != null && resp.getBody() != null) {
                        ProductDto p = resp.getBody();
                        livePrice = p.getPrice();
                        productName = p.getName();
                        category = p.getCategory();
                        imageUrl = p.getImageUrl();
                        availableStock = p.getStockQuantity();
                        approvalStatus = p.getApprovalStatus();
                    }
                } catch (Exception e) {
                    log.warn("Could not hydrate product details for productId {}: {}", item.getProductId(), e.getMessage());
                }

                // If live price is available, use it; otherwise fallback to priceAtAddition
                double effectivePrice = (livePrice != null) ? livePrice : (item.getPriceAtAddition() != null ? item.getPriceAtAddition() : 0.0);
                double priceAtAddition = item.getPriceAtAddition() != null ? item.getPriceAtAddition() : 0.0;

                // Compare prices: priceChanged is true if price has changed
                boolean priceChanged = Math.abs(effectivePrice - priceAtAddition) > 0.0001;

                // Calculate subtotal = currentPrice * quantity
                int qty = item.getQuantity() != null ? item.getQuantity() : 0;
                double itemSubtotal = Math.round(effectivePrice * qty * 100.0) / 100.0;

                totalPrice += itemSubtotal;
                totalQuantity += qty;

                CartItemResponse response = new CartItemResponse();
                response.setId(item.getId());
                response.setProductId(item.getProductId());
                response.setProductName(productName);
                response.setProductCategory(category);
                response.setProductImageUrl(imageUrl);
                response.setAvailableStock(availableStock);
                response.setApprovalStatus(approvalStatus);
                response.setQuantity(qty);
                response.setPriceAtAddition(priceAtAddition);
                response.setCurrentPrice(effectivePrice);
                response.setPriceChanged(priceChanged);
                response.setSubtotal(itemSubtotal);
                response.setCreatedAt(item.getCreatedAt());
                response.setUpdatedAt(item.getUpdatedAt());

                itemResponses.add(response);
            }
        }

        totalPrice = Math.round(totalPrice * 100.0) / 100.0;

        CartResponse cartResponse = new CartResponse();
        cartResponse.setId(cart.getId());
        cartResponse.setUserId(cart.getUserId());
        cartResponse.setTotalItems(totalItems);
        cartResponse.setTotalQuantity(totalQuantity);
        cartResponse.setTotalPrice(totalPrice);
        cartResponse.setGrandTotal(totalPrice); // Backward compatibility
        cartResponse.setCreatedAt(cart.getCreatedAt());
        cartResponse.setUpdatedAt(cart.getUpdatedAt());
        cartResponse.setItems(itemResponses);

        return cartResponse;
    }
}
