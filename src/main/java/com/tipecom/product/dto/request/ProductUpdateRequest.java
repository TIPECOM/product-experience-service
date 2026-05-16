package com.tipecom.product.dto.request;

import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProductUpdateRequest(

        String name,

        @Positive(message = "Price must be positive")
        BigDecimal price,

        Boolean active
) {}
