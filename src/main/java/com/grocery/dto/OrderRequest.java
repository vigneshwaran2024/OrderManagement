package com.grocery.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.Set;

public record OrderRequest(
        @NotNull(message = "Customer id is required")
        Long customerId,
        @NotEmpty(message = "At least one grocery item is required")
        Set<Long> itemIds,
        @NotNull(message = "Order date is required")
        LocalDate orderDate
) {
}
