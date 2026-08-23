package com.example.Backend_sales_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SaleItemRequest(
        @NotBlank String barcode,
        @NotNull @Positive Integer quantity
) {
}
