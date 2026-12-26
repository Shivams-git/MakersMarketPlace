package com.makers.marketplace.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class SellerProfileDtos {
    private SellerProfileDtos() {}

    public record ReplaceRequest(
            @NotBlank @Size(min = 2, max = 100) String storeName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 5, max = 1000) String description,
            @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> tags
    ) {}

    public record PatchRequest(
            @Size(min = 2, max = 100) String storeName,
            @Email @Size(max = 254) String email,
            @Size(min = 5, max = 1000) String description,
            @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> tags
    ) {}

    public record Response(Long id, String storeName, String email, String description, List<String> tags) {}
}
