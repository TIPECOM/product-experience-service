package com.tipecom.product.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductResponse(
        String id,
        String sku,
        String name,
        BigDecimal price,
        String categoryId,
        boolean active,
        Instant createdAt,
        Integer stockQuantity,   // from inventory-service; null on list views
        Double averageRating     // from review-service;    null on list views
) {}
