package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.dto.ProductSearchRequest;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Product controller with role-based access.
 *
 * PUBLIC (no auth required to browse):
 *   GET  /api/products               → all APPROVED/live products (store view)
 *   GET  /api/products/{id}          → single product details
 *
 * SELLER (requires SELLER role JWT, sellerId taken from X-Seller-Id header):
 *   POST /api/products/upload        → upload product (starts as PENDING)
 *   GET  /api/products/seller/{sid}  → seller's own products
 *
 * ADMIN (routed directly via API Gateway /api/admin/products/**):
 *   GET  /api/products/pending       → all PENDING products awaiting review
 *   PUT  /api/products/{id}/approve  → approve product (becomes APPROVED)
 *   PUT  /api/products/{id}/reject   → reject product with reason
 *   PUT  /api/products/{id}/delete   → soft delete product (sets status DELETED)
 *
 * INTERNAL / STOCK:
 *   PUT  /api/products/{id}/reduce-stock
 *   PUT  /api/products/{id}/restore-stock
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private com.ecommerce.productservice.service.CloudinaryService cloudinaryService;

    // ─── Public Store ─────────────────────────────────────────────────────────

    /** Returns all APPROVED products (visible to all customers). */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    /**
     * Advanced search with optional filters, sorting and pagination.
     *
     * Params: name, category, brand, sellerId, minPrice, maxPrice,
     *         sortBy (name|price|id|category|stockQuantity), sortDir (ASC|DESC),
     *         page (0-based), size (max 100).
     */
    @GetMapping("/search")
    public ResponseEntity<Page<Product>> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Long sellerId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {

        ProductSearchRequest req = new ProductSearchRequest();
        req.setName(name);
        req.setCategory(category);
        req.setBrand(brand);
        req.setSellerId(sellerId);
        req.setMinPrice(minPrice);
        req.setMaxPrice(maxPrice);
        req.setSortBy(sortBy);
        req.setSortDir(sortDir);
        req.setPage(page);
        req.setSize(size);

        return ResponseEntity.ok(productService.searchProducts(req));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Optional<Product> product = productService.getProductById(id);
        return product.map(ResponseEntity::ok)
                      .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ─── Seller Upload ────────────────────────────────────────────────────────

    /**
     * Seller uploads a new product with an image via multipart/form-data.
     * Product starts as PENDING awaiting admin approval.
     * The caller must send X-Seller-Id header (set by API gateway / auth filter from JWT).
     *
     * Parts:
     *   - product: JSON object with name, description, price, stockQuantity, category
     *   - image  : binary image file (JPEG, PNG, WEBP, GIF)
     */
    @PostMapping(value = "/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadProduct(
            @RequestPart("product") com.ecommerce.productservice.dto.ProductRequestDto productDto,
            @RequestPart(value = "image", required = false) org.springframework.web.multipart.MultipartFile image,
            @RequestHeader(value = "X-Seller-Id", required = false) Long sellerId) {

        if (sellerId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "X-Seller-Id header is required for product upload."));
        }

        if (image == null || image.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Product image file is required and cannot be empty."));
        }

        // Upload image to Cloudinary and retrieve secure HTTPS URL
        String imageUrl;
        try {
            imageUrl = cloudinaryService.uploadImage(image);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Image upload failed: " + e.getMessage()));
        }

        // Map DTO to Product entity
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setStockQuantity(productDto.getStockQuantity());
        product.setCategory(productDto.getCategory());
        product.setImageUrl(imageUrl);
        product.setSellerId(sellerId);

        Product saved = productService.uploadProduct(product);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Product submitted for admin approval. It will be visible in the store once approved.",
                "productId", String.valueOf(saved.getId()),
                "approvalStatus", saved.getApprovalStatus(),
                "imageUrl", saved.getImageUrl()
        ));
    }

    /** Get all products uploaded by a specific seller (any status). */
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Product>> getProductsBySeller(@PathVariable Long sellerId) {
        return ResponseEntity.ok(productService.getProductsBySeller(sellerId));
    }

    // ─── Admin Review & Management (direct access via Gateway) ───────────────

    /** List all PENDING products awaiting admin approval. */
    @GetMapping("/pending")
    public ResponseEntity<List<Product>> getPendingProducts() {
        return ResponseEntity.ok(productService.getPendingProducts());
    }

    /** Admin approves a product → it becomes APPROVED and visible in the store. */
    @PutMapping("/{id}/approve")
    public ResponseEntity<Map<String, String>> approveProduct(@PathVariable Long id) {
        Optional<Product> result = productService.approveProduct(id);
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Product not found: " + id));
        }
        Product approved = result.get();
        return ResponseEntity.ok(Map.of(
                "message", "Product approved and is now live in the store.",
                "productId", String.valueOf(id),
                "approvalStatus", approved.getApprovalStatus()
        ));
    }

    /** Admin rejects a product with an optional reason. */
    @PutMapping("/{id}/reject")
    public ResponseEntity<Map<String, String>> rejectProduct(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Product does not meet our guidelines.") String reason) {
        Optional<Product> result = productService.rejectProduct(id, reason);
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Product not found: " + id));
        }
        Product rejected = result.get();
        return ResponseEntity.ok(Map.of(
                "message", "Product rejected.",
                "productId", String.valueOf(id),
                "approvalStatus", rejected.getApprovalStatus(),
                "reason", reason
        ));
    }

    /** Soft-deletes a product by changing status to DELETED. */
    @PutMapping("/{id}/delete")
    public ResponseEntity<Map<String, String>> softDeleteProduct(@PathVariable Long id) {
        Optional<Product> result = productService.softDeleteProduct(id);
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Product not found: " + id));
        }
        return ResponseEntity.ok(Map.of(
                "message", "Product marked as DELETED.",
                "productId", String.valueOf(id),
                "approvalStatus", result.get().getApprovalStatus()
        ));
    }

    // ─── Stock Management (internal / order-service calls) ────────────────────

    @PutMapping("/{id}/reduce-stock")
    public ResponseEntity<String> reduceStock(@PathVariable Long id, @RequestParam int qty) {
        boolean success = productService.reduceStock(id, qty);
        if (success) return ResponseEntity.ok("Stock reduced successfully");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Insufficient stock or product not found");
    }

    @PutMapping("/{id}/restore-stock")
    public ResponseEntity<String> restoreStock(@PathVariable Long id, @RequestParam int qty) {
        boolean success = productService.restoreStock(id, qty);
        if (success) return ResponseEntity.ok("Stock restored successfully");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Product not found");
    }

    // ─── General CRUD (kept for backward compatibility / admin direct use) ────

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.saveProduct(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Optional<Product> existingProduct = productService.getProductById(id);
        if (existingProduct.isPresent()) {
            product.setId(id);
            return ResponseEntity.ok(productService.saveProduct(product));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}

