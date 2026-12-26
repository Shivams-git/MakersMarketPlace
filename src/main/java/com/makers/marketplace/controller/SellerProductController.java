package com.makers.marketplace.controller;

import com.makers.marketplace.domain.ProductStatus;
import com.makers.marketplace.dto.PageResponse;
import com.makers.marketplace.dto.ProductDtos.*;
import com.makers.marketplace.exception.BadRequestException;
import com.makers.marketplace.security.AuthenticatedUser;
import com.makers.marketplace.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

@RestController
@Validated
@RequestMapping("/api/seller/products")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Seller Listings", description = "Seller product creation, editing, status lifecycle, and photo upload")
public class SellerProductController {

    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public SellerProductController(ProductService productService, ObjectMapper objectMapper, Validator validator) {
        this.productService = productService;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @GetMapping
    @Operation(summary = "List the authenticated seller's own listings")
    public ResponseEntity<PageResponse<ProductResponse>> myProducts(
            @AuthenticationPrincipal AuthenticatedUser seller,
            @RequestParam(required = false) ProductStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Page<ProductResponse> results = productService.getSellerProducts(seller.getId(), status,
                PageRequest.of(page, size, Sort.by("id").ascending()));
        return ResponseEntity.ok(PageResponse.from(results, item -> item));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single listing owned by the authenticated seller")
    public ResponseEntity<ProductResponse> getMyProduct(
            @AuthenticationPrincipal AuthenticatedUser seller,
            @PathVariable @Min(1) Long id) {
        return ResponseEntity.ok(productService.getSellerProduct(seller.getId(), id));
    }

    @PostMapping
    @Operation(summary = "Create a new product listing (defaults to DRAFT)")
    public ResponseEntity<ProductResponse> createProduct(
            @AuthenticationPrincipal AuthenticatedUser seller,
            @Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(seller.getId(), request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing non-archived product listing owned by the seller")
    public ResponseEntity<ProductResponse> updateProduct(
            @AuthenticationPrincipal AuthenticatedUser seller,
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody ProductUpdateRequest request) {
        return ResponseEntity.ok(productService.updateProduct(seller.getId(), id, request));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update an owned product listing")
    public ResponseEntity<ProductResponse> patchProduct(
            @AuthenticationPrincipal AuthenticatedUser seller,
            @PathVariable @Min(1) Long id,
            @RequestBody JsonNode body) {
        if (!body.isObject()) throw new BadRequestException("PATCH body must be a JSON object");
        for (String field : new String[]{"title", "description", "category", "price", "stockQuantity", "photoUrl"}) {
            if (body.has(field) && body.get(field).isNull()) {
                throw new BadRequestException(field + " cannot be null when supplied");
            }
        }
        ProductPatchRequest request;
        try {
            request = objectMapper.convertValue(body, ProductPatchRequest.class);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("PATCH body contains invalid values");
        }
        Set<ConstraintViolation<ProductPatchRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
        return ResponseEntity.ok(productService.patchProduct(seller.getId(), id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Transition product status (DRAFT, PUBLISHED, ARCHIVED)")
    public ResponseEntity<ProductResponse> updateStatus(
            @AuthenticationPrincipal AuthenticatedUser seller,
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody ProductStatusRequest request) {
        return ResponseEntity.ok(productService.updateProductStatus(seller.getId(), id, request.status()));
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a product photo for an owned listing")
    public ResponseEntity<ProductResponse> uploadPhoto(
            @AuthenticationPrincipal AuthenticatedUser seller,
            @PathVariable @Min(1) Long id,
            @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(productService.uploadProductPhoto(seller.getId(), id, file));
    }
}
