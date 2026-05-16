package com.tipecom.product.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String code,
        String message,
        String path,
        List<String> errors,
        Instant timestamp
) {
    public static ErrorResponse of(int status, String code, String message, String path) {
        return new ErrorResponse(status, code, message, path, null, Instant.now());
    }

    public static ErrorResponse ofValidation(String path, List<String> errors) {
        return new ErrorResponse(400, "VALIDATION_ERROR", "Request validation failed", path, errors, Instant.now());
    }
}
