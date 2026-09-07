package com.example.Backend_sales_management.controller;

import com.example.Backend_sales_management.dto.AuthResponse;
import com.example.Backend_sales_management.dto.LoginRequest;
import com.example.Backend_sales_management.dto.RegisterRequest;
import com.example.Backend_sales_management.service.AuthService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Public authentication endpoints")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(
            security = {},
            summary = "Register a new user",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Authentication payload",
                            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
            }
    )
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(
            security = {},
            summary = "Login and receive JWT",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Authentication payload",
                            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
            }
    )
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
