package com.example.Backend_sales_management.dto;

import java.math.BigDecimal;

public record SaleItemResponse(
        Long productId,
        String productName,
        String barcode,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
