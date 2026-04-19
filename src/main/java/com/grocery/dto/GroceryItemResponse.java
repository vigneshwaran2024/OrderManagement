package com.grocery.dto;

import java.math.BigDecimal;

public record GroceryItemResponse(
        Long id,
        String name,
        String category,
        BigDecimal price,
        Integer quantity
) {
}
