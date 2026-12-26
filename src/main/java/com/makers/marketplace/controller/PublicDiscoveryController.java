package com.makers.marketplace.controller;

import com.makers.marketplace.dto.ProductDtos.ProductResponse;
import com.makers.marketplace.dto.PageResponse;
import com.makers.marketplace.service.FileStorageService;
import com.makers.marketplace.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@Validated
@RequestMapping("/api")
@Tag(name = "Public Discovery", description = "Browse published handmade products and serve product photos")
public class PublicDiscoveryController {

    private final ProductService productService;
    private final FileStorageService fileStorageService;

    public PublicDiscoveryController(ProductService productService, FileStorageService fileStorageService) {
        this.productService = productService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/health")
    @Operation(summary = "Service health check")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    @GetMapping("/products")
    @Operation(summary = "Search and filter published products by category, price range, or keyword")
    public ResponseEntity<PageResponse<ProductResponse>> listProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DecimalMin("0.00") BigDecimal minPrice,
            @RequestParam(required = false) @DecimalMin("0.00") BigDecimal maxPrice,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) @Positive Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Page<ProductResponse> results = productService.searchPublishedProducts(category, minPrice, maxPrice,
                q, ownerId, PageRequest.of(page, size, Sort.by("id").ascending()));
        return ResponseEntity.ok(PageResponse.from(results, item -> item));
    }

    @GetMapping("/products/tag/{tag}")
    @Operation(summary = "Find published products by maker category tag")
    public ResponseEntity<PageResponse<ProductResponse>> searchByTag(
            @PathVariable @Size(min = 1, max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Page<ProductResponse> results = productService.searchPublishedProductsByTag(tag,
                PageRequest.of(page, size, Sort.by("id").ascending()));
        return ResponseEntity.ok(PageResponse.from(results, item -> item));
    }

    @GetMapping("/products/owner/{ownerId}")
    @Operation(summary = "Find published products for a seller")
    public ResponseEntity<PageResponse<ProductResponse>> findByOwnerId(
            @PathVariable @Min(1) Long ownerId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Page<ProductResponse> results = productService.findPublishedProductsByOwner(ownerId,
                PageRequest.of(page, size, Sort.by("id").ascending()));
        return ResponseEntity.ok(PageResponse.from(results, item -> item));
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Get a single published product by ID")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable @Min(1) Long id) {
        return ResponseEntity.ok(productService.getPublishedProduct(id));
    }

    @GetMapping("/files/{filename:.+}")
    @Operation(summary = "Download an uploaded product photo")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        FileStorageService.LoadedFile loaded = fileStorageService.loadAsResource(filename);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(loaded.contentType()))
                .body(loaded.resource());
    }
}
