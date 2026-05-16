package com.tipecom.product.client.review.dto;

public record ReviewSummaryResponse(
        String productId,
        double averageRating,
        int totalReviews
) {
    public static ReviewSummaryResponse empty(String productId) {
        return new ReviewSummaryResponse(productId, 0.0, 0);
    }
}
