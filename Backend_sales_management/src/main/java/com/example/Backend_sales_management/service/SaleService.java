package com.example.Backend_sales_management.service;

import com.example.Backend_sales_management.dto.CreateSaleRequest;
import com.example.Backend_sales_management.dto.SaleItemRequest;
import com.example.Backend_sales_management.dto.SaleItemResponse;
import com.example.Backend_sales_management.dto.SaleResponse;
import com.example.Backend_sales_management.entity.Product;
import com.example.Backend_sales_management.entity.Sale;
import com.example.Backend_sales_management.entity.SaleItem;
import com.example.Backend_sales_management.entity.User;
import com.example.Backend_sales_management.repository.ProductRepository;
import com.example.Backend_sales_management.repository.SaleRepository;
import com.example.Backend_sales_management.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public SaleService(SaleRepository saleRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SaleResponse createSale(CreateSaleRequest request, Authentication authentication) {
        User currentUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Sale sale = new Sale();
        sale.setSaleCode("S-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        sale.setCustomerName(request.customerName());
        sale.setCreatedBy(currentUser);

        BigDecimal total = BigDecimal.ZERO;

        for (SaleItemRequest itemRequest : request.items()) {
            Product product = productRepository.findByBarcode(itemRequest.barcode())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found for barcode: " + itemRequest.barcode()));

            if (Boolean.FALSE.equals(product.getActive())) {
                throw new IllegalStateException("Product is inactive: " + product.getBarcode());
            }

            if (product.getStockQuantity() < itemRequest.quantity()) {
                throw new IllegalStateException("Not enough stock for barcode: " + product.getBarcode());
            }

            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
            productRepository.save(product);

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity()));
            total = total.add(subtotal);

            SaleItem saleItem = new SaleItem();
            saleItem.setSale(sale);
            saleItem.setProduct(product);
            saleItem.setQuantity(itemRequest.quantity());
            saleItem.setUnitPrice(product.getPrice());
            saleItem.setSubtotal(subtotal);
            sale.getItems().add(saleItem);
        }

        sale.setTotalAmount(total);
        Sale savedSale = saleRepository.save(sale);
        return toResponse(savedSale);
    }

    public List<SaleResponse> findMySales(Authentication authentication) {
        return saleRepository.findByCreatedBy_UsernameOrderByCreatedAtDesc(authentication.getName())
                .stream().map(SaleService::toResponse).toList();
    }

    public List<SaleResponse> findAll() {
        return saleRepository.findAll().stream().map(SaleService::toResponse).toList();
    }

    private static SaleResponse toResponse(Sale sale) {
        List<SaleItemResponse> items = sale.getItems().stream()
                .map(item -> new SaleItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getBarcode(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new SaleResponse(
                sale.getId(),
                sale.getSaleCode(),
                sale.getCustomerName(),
                sale.getTotalAmount(),
                sale.getCreatedAt(),
                sale.getCreatedBy().getUsername(),
                items
        );
    }
}
