package com.tipecom.product.client.catalog.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record CatalogProductResponse(
        String id,
        String sku,
        String name,
        BigDecimal price,
        String categoryId,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
