package com.example.Backend_sales_management.repository;

import com.example.Backend_sales_management.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByNameContainingIgnoreCaseOrBarcodeContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name,
            String barcode,
            String description,
            Pageable pageable
    );

    Optional<Product> findByBarcode(String barcode);

    boolean existsByBarcode(String barcode);
}
