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
@RequestMapping("/api/user")
@Tag(name = "User", description = "Endpoints for authenticated users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @GetMapping("/me")
    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('USER_PROFILE')")
    @Operation(
            summary = "Get authenticated user info",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Authenticated user payload",
                            content = @Content(schema = @Schema(implementation = Map.class)))
            }
    )
    public Map<String, Object> me(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "authorities", authentication.getAuthorities()
        );
    }
}
