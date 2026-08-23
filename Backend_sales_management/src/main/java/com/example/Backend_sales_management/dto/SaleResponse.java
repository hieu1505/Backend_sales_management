package com.example.Backend_sales_management.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        String saleCode,
        String customerName,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        String createdBy,
        List<SaleItemResponse> items
) {
}
