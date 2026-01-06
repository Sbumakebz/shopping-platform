package com.shopping.platform.products.adapters.in.rest;

import com.shopping.platform.products.application.service.ProductQueryService;
import com.shopping.platform.products.domain.model.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product Query Controller", description = "Endpoints for retrieving product information")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductQueryService service;

    @Operation(summary = "List all products", description = "Returns a list of all available products in the catalog")
    @PreAuthorize("hasAuthority('SCOPE_read')")
    @GetMapping
    public List<Product> all() {
        return service.all();
    }

    @Operation(
            summary = "Find products by category",
            description = "Retrieves a list of all products associated with a specific category ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful retrieval of product list"),
            @ApiResponse(responseCode = "400", description = "Invalid category ID supplied")
    })
    @PreAuthorize("hasAuthority('SCOPE_read')")
    @GetMapping("/category/{categoryId}")
    public List<Product> byCategory(
            @Parameter(description = "The unique identifier of the category", example = "electronics")
            @PathVariable String categoryId) {
        List<Product> products = service.byCategory(categoryId);

        // If the list is empty, Spring won't return 404 automatically.
        if (products.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No products found in this category");
        }

        return products;
    }

    @Operation(summary = "Get product by ID", description = "Returns a single product based on the unique String ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient scopes"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @PreAuthorize("hasAuthority('SCOPE_read')")
    @GetMapping("/{id}")
    public Product byId(
            @PathVariable String id) {
        Product product = service.byId(id);

        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        return product;
    }
}

