package com.marketplace.inventory.dto;

import java.math.BigDecimal;

public record UpdateInventoryRequest(
        int totalQuantity,
        BigDecimal price
) {}
