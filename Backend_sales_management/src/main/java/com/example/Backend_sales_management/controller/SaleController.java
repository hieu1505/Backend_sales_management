package com.example.Backend_sales_management.controller;

import com.example.Backend_sales_management.dto.CreateSaleRequest;
import com.example.Backend_sales_management.dto.SaleResponse;
import com.example.Backend_sales_management.service.SaleService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
@Tag(name = "Sales", description = "Sales endpoints")
@SecurityRequirement(name = "bearerAuth")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Create sale", description = "Requires ROLE_USER or ROLE_ADMIN")
    public SaleResponse create(@Valid @RequestBody CreateSaleRequest request, Authentication authentication) {
        return saleService.createSale(request, authentication);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Operation(summary = "Get my sales", description = "Requires ROLE_USER or ROLE_ADMIN")
    public List<SaleResponse> mySales(Authentication authentication) {
        return saleService.findMySales(authentication);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all sales", description = "Requires ROLE_ADMIN")
    public List<SaleResponse> allSales() {
        return saleService.findAll();
    }
}
