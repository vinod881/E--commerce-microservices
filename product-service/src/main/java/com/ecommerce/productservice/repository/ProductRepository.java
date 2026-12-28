package com.ecommerce.productservice.repository;

import com.ecommerce.productservice.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /** Products pending admin approval. */
    List<Product> findByApprovalStatus(String approvalStatus);

    /** All products uploaded by a specific seller. */
    List<Product> findBySellerId(Long sellerId);

    /** Products uploaded by a specific seller with a given approval status. */
    List<Product> findBySellerIdAndApprovalStatus(Long sellerId, String approvalStatus);

    /** Paginated search via Specification (for advanced filtering). */
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);
}
