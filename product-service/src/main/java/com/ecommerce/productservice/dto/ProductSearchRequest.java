package com.ecommerce.productservice.dto;

/**
 * DTO for advanced product search / filter request.
 * All fields are optional — unset fields are ignored in the dynamic query.
 */
public class ProductSearchRequest {

    private String name;          // LIKE search on product name
    private String category;      // exact match on category
    private String brand;         // LIKE search on brand (stored in description or dedicated field)
    private Long   sellerId;      // filter by specific seller
    private Double minPrice;      // minimum price (inclusive)
    private Double maxPrice;      // maximum price (inclusive)
    private Double minRating;     // minimum average rating (future Elasticsearch hook)
    private String sortBy;        // field to sort by: name, price, rating, createdAt
    private String sortDir;       // ASC | DESC
    private Integer page;         // 0-based page index (default 0)
    private Integer size;         // page size (default 20, max 100)

    public ProductSearchRequest() {}

    // ─── Getters & Setters ───────────────────────────────────────────────────

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }

    public Double getMinPrice() { return minPrice; }
    public void setMinPrice(Double minPrice) { this.minPrice = minPrice; }

    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }

    public Double getMinRating() { return minRating; }
    public void setMinRating(Double minRating) { this.minRating = minRating; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }

    public String getSortDir() { return sortDir; }
    public void setSortDir(String sortDir) { this.sortDir = sortDir; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }
}
