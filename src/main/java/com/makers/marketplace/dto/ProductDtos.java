package com.makers.marketplace.dto;

import com.makers.marketplace.domain.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public class ProductDtos {

    public record ProductCreateRequest(
            @NotBlank(message = "Title is required")
            @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
            String title,

            @NotBlank(message = "Description is required")
            @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
            String description,

            @NotBlank(message = "Category is required")
            @Size(min = 1, max = 40, message = "Category tag must be between 1 and 40 characters")
            String category,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.01", message = "Price must be greater than 0")
            BigDecimal price,

            @NotNull(message = "Stock quantity is required")
            @Min(value = 0, message = "Stock quantity cannot be negative")
            Integer stockQuantity,

            @Size(max = 500, message = "Photo URL must be at most 500 characters")
            String photoUrl,

            ProductStatus status
    ) {}

    public record ProductUpdateRequest(
            @NotBlank(message = "Title is required")
            @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters")
            String title,

            @NotBlank(message = "Description is required")
            @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters")
            String description,

            @NotBlank(message = "Category is required")
            @Size(min = 1, max = 40, message = "Category tag must be between 1 and 40 characters")
            String category,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.01", message = "Price must be greater than 0")
            BigDecimal price,

            @NotNull(message = "Stock quantity is required")
            @Min(value = 0, message = "Stock quantity cannot be negative")
            Integer stockQuantity,

            @Size(max = 500, message = "Photo URL must be at most 500 characters")
            String photoUrl
    ) {}

    public record ProductStatusRequest(
            @NotNull(message = "Status is required")
            ProductStatus status
    ) {}

    public record ProductPatchRequest(
            @Size(min = 2, max = 100, message = "Title must be between 2 and 100 characters") String title,
            @Size(min = 5, max = 1000, message = "Description must be between 5 and 1000 characters") String description,
            @Size(min = 1, max = 40, message = "Category tag must be between 1 and 40 characters") String category,
            @DecimalMin(value = "0.01", message = "Price must be greater than 0") BigDecimal price,
            @Min(value = 0, message = "Stock quantity cannot be negative") Integer stockQuantity,
            @Size(max = 500, message = "Photo URL must be at most 500 characters") String photoUrl
    ) {}

    public record ProductResponse(
            Long id,
            Long sellerId,
            String sellerName,
            String sellerStoreName,
            String title,
            String description,
            String category,
            BigDecimal price,
            int stockQuantity,
            String photoUrl,
            ProductStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
