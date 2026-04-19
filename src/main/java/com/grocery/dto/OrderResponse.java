package com.grocery.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderResponse(
        Long id,
        Long customerId,
        String customerName,
        List<GroceryItemResponse> items,
        LocalDate orderDate,
        BigDecimal totalPrice
) {
}
