package com.tipecom.product.client.catalog;

import com.tipecom.product.client.catalog.dto.CatalogPagedResponse;
import com.tipecom.product.client.catalog.dto.CatalogProductResponse;
import com.tipecom.product.dto.request.ProductCreateRequest;
import com.tipecom.product.dto.request.ProductFilterRequest;
import com.tipecom.product.dto.request.ProductUpdateRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductCatalogClient {

    Mono<CatalogProductResponse> getProductById(String id);

    Mono<CatalogPagedResponse<CatalogProductResponse>> getProducts(ProductFilterRequest filter, int page, int size);

    Flux<CatalogProductResponse> getProductsByCategory(String categoryId);

    Flux<CatalogProductResponse> searchProducts(String query);

    Mono<CatalogProductResponse> createProduct(ProductCreateRequest request);

    Mono<CatalogProductResponse> updateProduct(String id, ProductUpdateRequest request);

    Mono<Void> deleteProduct(String id);
}
