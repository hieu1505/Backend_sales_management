package com.example.Backend_sales_management.service;

import com.example.Backend_sales_management.dto.ProductRequest;
import com.example.Backend_sales_management.dto.ProductResponse;
import com.example.Backend_sales_management.dto.PageResponse;
import com.example.Backend_sales_management.entity.Product;
import com.example.Backend_sales_management.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsByBarcode(request.barcode())) {
            throw new IllegalArgumentException("Barcode already exists");
        }
        Product product = new Product();
        apply(product, request);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        productRepository.findByBarcode(request.barcode())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Barcode already exists");
                });

        apply(product, request);
        return toResponse(productRepository.save(product));
    }

    public PageResponse<ProductResponse> findAll(String search, Pageable pageable) {
        String normalizedSearch = search == null ? "" : search.trim();
        Page<Product> page = normalizedSearch.isEmpty()
                ? productRepository.findAll(pageable)
                : productRepository.findByNameContainingIgnoreCaseOrBarcodeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        normalizedSearch,
                        normalizedSearch,
                        normalizedSearch,
                        pageable
                );

        return PageResponse.from(page.map(ProductService::toResponse));
    }

    public ProductResponse findById(Long id) {
        return toResponse(productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found")));
    }

    public ProductResponse findByBarcode(String barcode) {
        return toResponse(productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new IllegalArgumentException("Product not found")));
    }

    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        productRepository.delete(product);
    }

    private void apply(Product product, ProductRequest request) {
        product.setName(request.name());
        product.setBarcode(request.barcode());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(request.active() == null || request.active());
    }

    private static ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getBarcode(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
