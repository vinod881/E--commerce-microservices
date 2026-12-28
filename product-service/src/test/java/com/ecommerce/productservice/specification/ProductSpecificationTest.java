package com.ecommerce.productservice.specification;

import com.ecommerce.productservice.dto.ProductSearchRequest;
import com.ecommerce.productservice.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProductSpecification — Unit Tests")
class ProductSpecificationTest {

    @Test
    @DisplayName("Empty request — creates a non-null specification")
    void emptyRequest_createsNonNullSpec() {
        ProductSearchRequest request = new ProductSearchRequest();
        Specification<Product> spec = ProductSpecification.of(request);
        assertThat(spec).isNotNull();
    }

    @Test
    @DisplayName("Name filter — specification is created")
    void nameFilter_specIsCreated() {
        ProductSearchRequest request = new ProductSearchRequest();
        request.setName("phone");
        Specification<Product> spec = ProductSpecification.of(request);
        assertThat(spec).isNotNull();
    }

    @Test
    @DisplayName("Full filters — specification is created with all fields")
    void fullFilters_specIsCreated() {
        ProductSearchRequest request = new ProductSearchRequest();
        request.setName("Samsung");
        request.setCategory("Electronics");
        request.setBrand("Samsung");
        request.setSellerId(1L);
        request.setMinPrice(100.0);
        request.setMaxPrice(5000.0);
        request.setSortBy("price");
        request.setSortDir("DESC");
        request.setPage(0);
        request.setSize(20);

        Specification<Product> spec = ProductSpecification.of(request);
        assertThat(spec).isNotNull();
    }
}
