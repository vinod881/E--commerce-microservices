package com.ecommerce.productservice.specification;

import com.ecommerce.productservice.dto.ProductSearchRequest;
import com.ecommerce.productservice.entity.Product;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specification builder for dynamic product search.
 *
 * Supports:
 *   - Name LIKE search (case-insensitive)
 *   - Category exact match
 *   - Seller filter
 *   - Price range (min / max)
 *   - Only APPROVED products in the public store
 *
 * Future Elasticsearch hook: when ES is connected, this Specification layer
 * remains for DB fallback queries; the search controller can switch the source.
 */
public class ProductSpecification implements Specification<Product> {

    private final ProductSearchRequest request;

    public ProductSpecification(ProductSearchRequest request) {
        this.request = request;
    }

    @Override
    public Predicate toPredicate(Root<Product> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        List<Predicate> predicates = new ArrayList<>();

        // Always filter to APPROVED products for public search
        predicates.add(cb.equal(root.get("approvalStatus"), "APPROVED"));

        // Name LIKE (case-insensitive)
        if (request.getName() != null && !request.getName().isBlank()) {
            predicates.add(cb.like(
                cb.lower(root.get("name")),
                "%" + request.getName().toLowerCase().trim() + "%"
            ));
        }

        // Category exact match (case-insensitive)
        if (request.getCategory() != null && !request.getCategory().isBlank()) {
            predicates.add(cb.equal(
                cb.lower(root.get("category")),
                request.getCategory().toLowerCase().trim()
            ));
        }

        // Brand / keyword in description LIKE (future dedicated field hook)
        if (request.getBrand() != null && !request.getBrand().isBlank()) {
            String pattern = "%" + request.getBrand().toLowerCase().trim() + "%";
            Predicate brandInName = cb.like(cb.lower(root.get("name")), pattern);
            Predicate brandInDesc = cb.like(cb.lower(root.get("description")), pattern);
            predicates.add(cb.or(brandInName, brandInDesc));
        }

        // Seller filter
        if (request.getSellerId() != null) {
            predicates.add(cb.equal(root.get("sellerId"), request.getSellerId()));
        }

        // Price range
        if (request.getMinPrice() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("price"), request.getMinPrice()));
        }
        if (request.getMaxPrice() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("price"), request.getMaxPrice()));
        }

        // Stock > 0 (in-stock only)
        predicates.add(cb.greaterThan(root.get("stockQuantity"), 0));

        return cb.and(predicates.toArray(new Predicate[0]));
    }

    /**
     * Factory method for cleaner call-sites.
     */
    public static Specification<Product> of(ProductSearchRequest request) {
        return new ProductSpecification(request);
    }
}
