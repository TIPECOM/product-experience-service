package com.tipecom.product.client.review;

import com.tipecom.product.client.review.dto.ReviewSummaryResponse;
import reactor.core.publisher.Mono;

public interface ProductReviewClient {

    Mono<ReviewSummaryResponse> getReviewSummary(String productId);
}
