package com.marketplace.inventory.command;

import java.util.UUID;

public record ReserveInventoryCommand(
        UUID orderId,
        UUID itemId,
        int quantity
) {}
