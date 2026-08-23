package com.example.Backend_sales_management.dto;

public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String username,
        String fullName,
        String email,
        String role
) {
}
