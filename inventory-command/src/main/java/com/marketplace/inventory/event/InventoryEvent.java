package com.marketplace.inventory.event;

import java.time.Instant;
import java.util.UUID;

public record InventoryEvent(
        UUID itemId,
        Instant occurredAt
) {
}
