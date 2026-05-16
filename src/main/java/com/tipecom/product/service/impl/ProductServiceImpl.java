package com.tipecom.product.service.impl;

import com.tipecom.product.client.catalog.ProductCatalogClient;
import com.tipecom.product.client.catalog.dto.CatalogProductResponse;
import com.tipecom.product.dto.request.ProductCreateRequest;
import com.tipecom.product.dto.request.ProductFilterRequest;
import com.tipecom.product.dto.request.ProductUpdateRequest;
import com.tipecom.product.dto.response.PagedResponse;
import com.tipecom.product.dto.response.ProductResponse;
import com.tipecom.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductCatalogClient productCatalogClient;

    public Mono<ProductResponse> createProduct(ProductCreateRequest request){
        return productCatalogClient.createProduct(request)
                .map(this::toResponse)
                .doOnSuccess(r->
                        log.info("Product Created: id={} and sku={}",r.id(),r.sku()));
    }

    // ─────────────────────────────────────────────
    // Stubs — implemented in later guides
    // ─────────────────────────────────────────────

    @Override
    public Mono<ProductResponse> getProductById(String id) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-04"));
    }

    @Override
    public Mono<PagedResponse<ProductResponse>> getProducts(ProductFilterRequest filter, int page, int size) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-05"));
    }

    @Override
    public Flux<ProductResponse> getProductsByCategory(String categoryId) {
        return Flux.error(new UnsupportedOperationException("Implemented in GUIDE-06"));
    }

    @Override
    public Flux<ProductResponse> searchProducts(String query) {
        return Flux.error(new UnsupportedOperationException("Implemented in GUIDE-07"));
    }

    @Override
    public Mono<ProductResponse> updateProduct(String id, ProductUpdateRequest request) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-02"));
    }

    @Override
    public Mono<Void> deleteProduct(String id) {
        return Mono.error(new UnsupportedOperationException("Implemented in GUIDE-03"));
    }


    private ProductResponse toResponse(CatalogProductResponse catalog) {
        return new ProductResponse(
                catalog.id(),
                catalog.sku(),
                catalog.name(),
                catalog.price(),
                catalog.categoryId(),
                catalog.active(),
                catalog.createdAt(),
                null,   // stockQuantity — enriched in GUIDE-19
                null    // averageRating — enriched in GUIDE-19
        );
    }
}
