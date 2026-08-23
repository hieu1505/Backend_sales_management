package com.example.Backend_sales_management.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateSaleRequest(
        @Size(max = 150) String customerName,
        @NotEmpty List<@Valid SaleItemRequest> items
) {
}
