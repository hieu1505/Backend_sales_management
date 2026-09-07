package com.example.Backend_sales_management.controller;

import com.example.Backend_sales_management.dto.CreateSaleRequest;
import com.example.Backend_sales_management.dto.PageResponse;
import com.example.Backend_sales_management.dto.SaleResponse;
import com.example.Backend_sales_management.service.SaleService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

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
    @PreAuthorize("hasAuthority('SALE_CREATE')")
    @Operation(
            summary = "Create sale",
            description = "Requires SALE_CREATE",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Created sale",
                            content = @Content(schema = @Schema(implementation = SaleResponse.class)))
            }
    )
    public SaleResponse create(@Valid @RequestBody CreateSaleRequest request, Authentication authentication) {
        return saleService.createSale(request, authentication);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAuthority('SALE_READ_OWN')")
    @Operation(
            summary = "Get my sales",
            description = "Requires SALE_READ_OWN and supports search, page, and size",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Paginated sales for current user",
                            content = @Content(schema = @Schema(implementation = PageResponse.class)))
            }
    )
    public PageResponse<SaleResponse> mySales(Authentication authentication,
                                             @Parameter(description = "Free-text search across sale code and customer name", example = "john")
                                             @RequestParam(defaultValue = "") String search,
                                             @Parameter(description = "Zero-based page index", example = "0")
                                             @RequestParam(defaultValue = "0") int page,
                                             @Parameter(description = "Page size", example = "10")
                                             @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return saleService.findMySales(authentication, search, pageable);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SALE_READ_ALL')")
    @Operation(
            summary = "Get all sales",
            description = "Requires SALE_READ_ALL and supports search, page, and size",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Paginated sales list",
                            content = @Content(schema = @Schema(implementation = PageResponse.class)))
            }
    )
    public PageResponse<SaleResponse> allSales(
            @Parameter(description = "Free-text search across sale code, customer name, and creator username", example = "s-")
            @RequestParam(defaultValue = "") String search,
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return saleService.findAll(search, pageable);
    }
}
