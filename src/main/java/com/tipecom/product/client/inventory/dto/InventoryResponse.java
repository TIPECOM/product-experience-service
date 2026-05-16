package com.tipecom.product.client.inventory.dto;

public record InventoryResponse(
        String productId,
        int stockQuantity,
        boolean available
) {
    public static InventoryResponse empty(String productId) {
        return new InventoryResponse(productId, 0, false);
    }
}
