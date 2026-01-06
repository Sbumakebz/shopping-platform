package com.shopping.platform.category.adapters.in.rest;

import com.shopping.platform.category.application.service.CategoryQueryService;
import com.shopping.platform.category.domain.model.Category;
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
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Category Controller", description = "Endpoints for retrieving category information")
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {

    private final CategoryQueryService service;

    @Operation(summary = "List all categories", description = "Returns a list of all active categories")
    @PreAuthorize("hasAuthority('SCOPE_read')")
    @GetMapping
    public List<Category> all() {
        return service.findAll();
    }

    @Operation(summary = "Get category by ID", description = "Returns a single category by its unique ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient scopes"),
            @ApiResponse(responseCode = "404", description = "Category not found")
    })
    @PreAuthorize("hasAuthority('SCOPE_read')")
    @GetMapping("/{id}")
    public Category byId(@PathVariable String id) {
        Category category = service.findById(id);

        if (category == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        }

        return category;
    }

    @Operation(summary = "Find sub-categories", description = "Retrieves all children categories for a given parent ID")
    @PreAuthorize("hasAuthority('SCOPE_read')")
    @GetMapping("/parent/{parentId}")
    public List<Category> byParent(
            @Parameter(description = "ID of the parent category", example = "electronics")
            @PathVariable String parentId) {
        List<Category> subCategories = service.findByParentId(parentId);

        if (subCategories.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No sub-categories found for this parent");
        }

        return subCategories;
    }
}