package com.marketplace.inventory.dto;

import java.math.BigDecimal;

public record CreateInventoryRequest(
        String name,
        int totalQuantity,
        BigDecimal price
) {}
