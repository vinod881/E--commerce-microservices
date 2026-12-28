package com.ecommerce.productservice.entity;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * Product entity.
 *
 * Approval workflow:
 *   - Seller uploads a product → approvalStatus = PENDING
 *   - Admin approves           → approvalStatus = APPROVED (visible in store)
 *   - Admin rejects            → approvalStatus = REJECTED (seller notified)
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_seller", columnList = "sellerId"),
    @Index(name = "idx_product_status", columnList = "approvalStatus"),
    @Index(name = "idx_product_category", columnList = "category")
})
public class Product implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private Double price;

    private Integer stockQuantity;

    /** Optimistic locking version to prevent concurrent stock updates. */
    @Version
    private Long version;

    private String category;

    /** The user ID of the SELLER who uploaded this product. */
    private Long sellerId;

    /** Cloudinary secure image URL */
    @Column(length = 1000)
    private String imageUrl;

    /**
     * Approval / lifecycle status for this product.
     *
     * Values:
     *   PENDING     → seller uploaded, awaiting admin review
     *   APPROVED    → visible in the public store
     *   REJECTED    → admin rejected (seller notified, not shown in store)
     *   OUT_OF_STOCK→ was approved but stock reached 0 (auto-set by order-service)
     *   DELETED     → soft-deleted by seller or admin (never shown)
     *
     * Only APPROVED and OUT_OF_STOCK products appear in the public store listing;
     * OUT_OF_STOCK ones show as unavailable.
     */
    @Column(nullable = false)
    private String approvalStatus = "PENDING";

    /** Reason provided by admin when rejecting a product (optional). */
    private String rejectionReason;

    public Product() {}

    public Product(Long id, String name, String description, Double price,
                   Integer stockQuantity, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
    }

    public Product(Long id, String name, String description, Double price,
                   Integer stockQuantity, String category, String imageUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.imageUrl = imageUrl;
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}

