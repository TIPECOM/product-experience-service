package com.tipecom.product.graphql;

import com.tipecom.product.dto.request.ProductCreateRequest;
import com.tipecom.product.dto.response.ProductResponse;
import com.tipecom.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Mono;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ProductGraphQlController {
    private final ProductService productService;

    public Mono<ProductResponse> createProduct(ProductCreateRequest request){
        return productService.createProduct(request);
    }

}
