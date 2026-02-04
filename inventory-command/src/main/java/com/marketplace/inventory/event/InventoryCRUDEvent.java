package com.marketplace.inventory.event;

import java.time.Instant;
import java.util.UUID;

public record InventoryCRUDEvent(
        UUID itemId,
        Instant occurredAt,
        String name,
        String eventType,   // CREATED | UPDATED
        int quantity, // total quantity
        java.math.BigDecimal price
) {}
