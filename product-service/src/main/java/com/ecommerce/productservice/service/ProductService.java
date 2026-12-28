package com.ecommerce.productservice.service;

import com.ecommerce.productservice.dto.ProductSearchRequest;
import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.event.ProductEventProducer;
import com.ecommerce.productservice.repository.ProductRepository;
import com.ecommerce.productservice.specification.ProductSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Product business logic including the admin approval workflow.
 *
 * Approval flow:
 *   Seller uploads → status=PENDING
 *   Admin approves  → status=APPROVED  (product visible in store)
 *   Admin rejects   → status=REJECTED  (reason stored)
 *
 * Caching:
 *   - getAllProducts     cached under "products"
 *   - getProductById    cached under "product" keyed by id
 *   - Mutations evict   both caches to maintain consistency
 *
 * Events (Kafka):
 *   - PRODUCT_APPROVED / PRODUCT_REJECTED published on admin action
 *   - STOCK_REDUCED / STOCK_RESTORED published on inventory changes
 */
@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductEventProducer eventProducer;

    // ─── Public Store ─────────────────────────────────────────────────────────

    @Cacheable(value = "products", key = "'all'")
    public List<Product> getAllProducts() {
        log.debug("Cache MISS – loading all products from DB");
        List<Product> approved   = productRepository.findByApprovalStatus("APPROVED");
        List<Product> outOfStock = productRepository.findByApprovalStatus("OUT_OF_STOCK");
        List<Product> all = new ArrayList<>(approved);
        all.addAll(outOfStock);
        return all;
    }

    @Cacheable(value = "product", key = "#id")
    public Optional<Product> getProductById(Long id) {
        log.debug("Cache MISS – loading product {} from DB", id);
        return productRepository.findById(id);
    }

    // ─── Seller Operations ────────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public Product uploadProduct(Product product) {
        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);
        product.setApprovalStatus("PENDING");
        Product saved = productRepository.save(product);
        log.info("[{}] Product uploaded by seller {} – PENDING admin approval. productId={}",
                correlationId, product.getSellerId(), saved.getId());
        MDC.clear();
        return saved;
    }

    public List<Product> getProductsBySeller(Long sellerId) {
        return productRepository.findBySellerId(sellerId);
    }

    // ─── Admin Operations ─────────────────────────────────────────────────────

    public List<Product> getPendingProducts() {
        return productRepository.findByApprovalStatus("PENDING");
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "product", key = "#id")
    })
    public Optional<Product> approveProduct(Long id) {
        return productRepository.findById(id).map(p -> {
            p.setApprovalStatus("APPROVED");
            p.setRejectionReason(null);
            Product saved = productRepository.save(p);
            log.info("Product APPROVED by admin. productId={}, seller={}", id, p.getSellerId());
            eventProducer.publishProductApproved(p.getId(), p.getSellerId(), p.getName());
            return saved;
        });
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "product", key = "#id")
    })
    public Optional<Product> rejectProduct(Long id, String reason) {
        return productRepository.findById(id).map(p -> {
            p.setApprovalStatus("REJECTED");
            p.setRejectionReason(reason);
            Product saved = productRepository.save(p);
            log.info("Product REJECTED by admin. productId={}, seller={}, reason={}", id, p.getSellerId(), reason);
            eventProducer.publishProductRejected(p.getId(), p.getSellerId(), p.getName(), reason);
            return saved;
        });
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "product", key = "#id")
    })
    public Optional<Product> softDeleteProduct(Long id) {
        return productRepository.findById(id).map(p -> {
            p.setApprovalStatus("DELETED");
            Product saved = productRepository.save(p);
            log.info("Product soft-DELETED. productId={}, seller={}", id, p.getSellerId());
            return saved;
        });
    }

    // ─── Advanced Search (JPA Specification + Pagination) ────────────────────

    /**
     * Dynamic search with filters: name, category, brand, seller, price range.
     * Future Elasticsearch hook: swap this method's body to use ES client.
     */
    public Page<Product> searchProducts(ProductSearchRequest request) {
        // Resolve page / size with bounds
        int page = (request.getPage() != null && request.getPage() >= 0) ? request.getPage() : 0;
        int size = (request.getSize() != null && request.getSize() > 0) ? Math.min(request.getSize(), 100) : 20;

        // Resolve sort
        String sortBy  = (request.getSortBy() != null && !request.getSortBy().isBlank()) ? request.getSortBy() : "id";
        Sort.Direction dir = "DESC".equalsIgnoreCase(request.getSortDir()) ? Sort.Direction.DESC : Sort.Direction.ASC;

        // Only allow safe sort fields to prevent injection
        if (!List.of("name", "price", "id", "category", "stockQuantity").contains(sortBy)) {
            sortBy = "id";
        }

        PageRequest pageable = PageRequest.of(page, size, Sort.by(dir, sortBy));
        Page<Product> result = productRepository.findAll(ProductSpecification.of(request), pageable);

        log.debug("Product search: filters={name={}, category={}, brand={}, priceRange=[{},{}]}, page={}/{}, total={}",
                request.getName(), request.getCategory(), request.getBrand(),
                request.getMinPrice(), request.getMaxPrice(), page, result.getTotalPages(), result.getTotalElements());

        return result;
    }

    // ─── General CRUD ─────────────────────────────────────────────────────────

    @CachePut(value = "product", key = "#result.id")
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @CacheEvict(value = {"products", "product"}, allEntries = true)
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    // ─── Stock Management (with Optimistic Locking + Kafka) ──────────────────

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "product", key = "#id")
    })
    public boolean reduceStock(Long id, int quantity) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            if (product.getStockQuantity() >= quantity) {
                int newStock = product.getStockQuantity() - quantity;
                product.setStockQuantity(newStock);
                if (newStock == 0 && "APPROVED".equals(product.getApprovalStatus())) {
                    product.setApprovalStatus("OUT_OF_STOCK");
                    log.info("Product {} is now OUT_OF_STOCK", id);
                }
                productRepository.save(product);
                eventProducer.publishStockUpdated(id, product.getSellerId(), product.getName(), newStock, "STOCK_REDUCED");
                return true;
            }
        }
        return false;
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "products", allEntries = true),
            @CacheEvict(value = "product", key = "#id")
    })
    public boolean restoreStock(Long id, int quantity) {
        Optional<Product> productOpt = productRepository.findById(id);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            product.setStockQuantity(product.getStockQuantity() + quantity);
            if ("OUT_OF_STOCK".equals(product.getApprovalStatus())) {
                product.setApprovalStatus("APPROVED");
                log.info("Product {} restocked → back to APPROVED", id);
            }
            productRepository.save(product);
            eventProducer.publishStockUpdated(id, product.getSellerId(), product.getName(),
                    product.getStockQuantity(), "STOCK_RESTORED");
            return true;
        }
        return false;
    }
}
