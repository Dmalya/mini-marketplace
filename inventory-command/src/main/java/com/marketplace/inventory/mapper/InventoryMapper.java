package com.marketplace.inventory.mapper;

import com.marketplace.inventory.dto.InventoryResponse;
import com.marketplace.inventory.model.InventoryItem;

public final class InventoryMapper {

    private InventoryMapper() {}

    public static InventoryResponse toResponse(InventoryItem item) {
        return new InventoryResponse(
                item.getId(),
                item.getName(),
                item.getTotalQuantity(),
                item.getReservedQuantity(),
                item.getPrice(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
