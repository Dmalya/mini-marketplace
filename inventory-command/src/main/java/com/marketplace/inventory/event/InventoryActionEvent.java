package com.marketplace.inventory.event;

import java.time.Instant;
import java.util.UUID;

public record InventoryActionEvent (
        UUID itemId,
        Instant occurredAt,
        String eventType, // RESERVED or RELEASED
        int quantity // to be reserved or released
) {}
