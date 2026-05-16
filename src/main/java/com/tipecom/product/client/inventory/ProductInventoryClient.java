package com.tipecom.product.client.inventory;

import com.tipecom.product.client.inventory.dto.InventoryResponse;
import reactor.core.publisher.Mono;

public interface ProductInventoryClient {

    Mono<InventoryResponse> getInventory(String productId);
}
