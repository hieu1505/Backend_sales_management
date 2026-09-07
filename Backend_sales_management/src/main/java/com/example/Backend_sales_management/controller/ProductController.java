package com.example.Backend_sales_management.controller;

import com.example.Backend_sales_management.dto.ProductRequest;
import com.example.Backend_sales_management.dto.PageResponse;
import com.example.Backend_sales_management.dto.ProductResponse;
import com.example.Backend_sales_management.service.ProductService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Product endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(
            summary = "List products",
            description = "Supports search, page, and size",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Paginated list of products",
                            content = @Content(schema = @Schema(implementation = PageResponse.class))
                    )
            }
    )
    public PageResponse<ProductResponse> findAll(
            @Parameter(description = "Free-text search across name, barcode, and description", example = "milk")
            @RequestParam(defaultValue = "") String search,
            @Parameter(description = "Zero-based page index", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return productService.findAll(search, pageable);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get product by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product detail",
                            content = @Content(schema = @Schema(implementation = ProductResponse.class)))
            }
    )
    public ProductResponse findById(@PathVariable Long id) {
        return productService.findById(id);
    }

    @GetMapping("/barcode/{barcode}")
    @Operation(
            summary = "Get product by barcode",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product detail",
                            content = @Content(schema = @Schema(implementation = ProductResponse.class)))
            }
    )
    public ProductResponse findByBarcode(@PathVariable String barcode) {
        return productService.findByBarcode(barcode);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PRODUCT_MANAGE')")
    @Operation(
            summary = "Create product",
            description = "Requires PRODUCT_MANAGE",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Created product",
                            content = @Content(schema = @Schema(implementation = ProductResponse.class)))
            }
    )
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_MANAGE')")
    @Operation(
            summary = "Update product",
            description = "Requires PRODUCT_MANAGE",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Updated product",
                            content = @Content(schema = @Schema(implementation = ProductResponse.class)))
            }
    )
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_MANAGE')")
    @Operation(summary = "Delete product", description = "Requires PRODUCT_MANAGE")
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}
