package com.example.Backend_sales_management.controller;

import com.example.Backend_sales_management.dto.CreateSaleRequest;
import com.example.Backend_sales_management.dto.SaleResponse;
import com.example.Backend_sales_management.service.SaleService;
import jakarta.validation.Valid;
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
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public SaleResponse create(@Valid @RequestBody CreateSaleRequest request, Authentication authentication) {
        return saleService.createSale(request, authentication);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<SaleResponse> mySales(Authentication authentication) {
        return saleService.findMySales(authentication);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<SaleResponse> allSales() {
        return saleService.findAll();
    }
}
