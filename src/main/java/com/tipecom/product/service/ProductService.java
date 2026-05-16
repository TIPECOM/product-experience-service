package com.tipecom.product.service;

import com.tipecom.product.dto.request.ProductCreateRequest;
import com.tipecom.product.dto.request.ProductFilterRequest;
import com.tipecom.product.dto.request.ProductUpdateRequest;
import com.tipecom.product.dto.response.PagedResponse;
import com.tipecom.product.dto.response.ProductResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ProductService {

    Mono<ProductResponse> getProductById(String id);

    Mono<PagedResponse<ProductResponse>> getProducts(ProductFilterRequest filter, int page, int size);

    Flux<ProductResponse> getProductsByCategory(String categoryId);

    Flux<ProductResponse> searchProducts(String query);

    Mono<ProductResponse> createProduct(ProductCreateRequest request);

    Mono<ProductResponse> updateProduct(String id, ProductUpdateRequest request);

    Mono<Void> deleteProduct(String id);
}
