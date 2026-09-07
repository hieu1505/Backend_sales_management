package com.example.Backend_sales_management.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Endpoints reserved for ADMIN_DASHBOARD")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    @GetMapping("/dashboard")
    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('ADMIN_DASHBOARD')")
    @Operation(
            summary = "Admin dashboard access",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Dashboard access payload",
                            content = @Content(schema = @Schema(implementation = Map.class)))
            }
    )
    public Map<String, Object> dashboard(Authentication authentication) {
        return Map.of(
                "message", "Admin access granted",
                "username", authentication.getName()
        );
    }
}
