package com.example.Backend_sales_management.repository;

import com.example.Backend_sales_management.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByBarcode(String barcode);

    boolean existsByBarcode(String barcode);
}
