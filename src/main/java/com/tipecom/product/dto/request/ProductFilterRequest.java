package com.tipecom.product.dto.request;

import java.math.BigDecimal;

public record ProductFilterRequest(
        String categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean active
) {}
