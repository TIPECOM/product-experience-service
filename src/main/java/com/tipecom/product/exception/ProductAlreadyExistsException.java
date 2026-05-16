package com.tipecom.product.exception;

public class ProductAlreadyExistsException extends RuntimeException {

    private final String sku;

    public ProductAlreadyExistsException(String sku) {
        super("Product already exists with SKU: " + sku);
        this.sku = sku;
    }

    public String getSku() {
        return sku;
    }
}
