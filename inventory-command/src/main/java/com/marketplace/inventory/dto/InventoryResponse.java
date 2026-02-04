package com.marketplace.inventory.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID id,
        String name,
        int totalQuantity,
        int reservedQuantity,
        BigDecimal price,
        Instant createdAt,
        Instant updatedAt
) {}
