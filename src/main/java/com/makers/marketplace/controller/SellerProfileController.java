package com.makers.marketplace.controller;

import com.makers.marketplace.dto.PageResponse;
import com.makers.marketplace.dto.SellerProfileDtos.PatchRequest;
import com.makers.marketplace.dto.SellerProfileDtos.ReplaceRequest;
import com.makers.marketplace.dto.SellerProfileDtos.Response;
import com.makers.marketplace.exception.BadRequestException;
import com.makers.marketplace.security.AuthenticatedUser;
import com.makers.marketplace.service.SellerProfileService;
import jakarta.validation.Valid;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

@RestController
@Validated
@RequestMapping("/api")
public class SellerProfileController {
    private final SellerProfileService profileService;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public SellerProfileController(SellerProfileService profileService, ObjectMapper objectMapper, Validator validator) {
        this.profileService = profileService;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @GetMapping("/profiles")
    public ResponseEntity<PageResponse<Response>> findAll(
            @RequestParam(required = false) @Size(max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(profileService.findAll(tag, PageRequest.of(page, size, Sort.by("id").ascending())));
    }

    @GetMapping("/profiles/tag/{tag}")
    public ResponseEntity<PageResponse<Response>> searchByTag(
            @PathVariable @NotBlank @Size(max = 40) String tag,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(profileService.findAll(tag, PageRequest.of(page, size, Sort.by("id").ascending())));
    }

    @GetMapping("/profiles/{id}")
    public ResponseEntity<Response> findById(@PathVariable @Min(1) Long id) {
        return ResponseEntity.ok(profileService.get(id));
    }

    @GetMapping("/seller/profile")
    public ResponseEntity<Response> myProfile(@AuthenticationPrincipal AuthenticatedUser seller) {
        return ResponseEntity.ok(profileService.get(seller.getId()));
    }

    @PostMapping("/seller/profile")
    public ResponseEntity<Response> create(@AuthenticationPrincipal AuthenticatedUser seller,
                                           @Valid @RequestBody ReplaceRequest request) {
        return ResponseEntity.status(201).body(profileService.create(seller.getId(), request));
    }

    @PutMapping("/seller/profile")
    public ResponseEntity<Response> replace(@AuthenticationPrincipal AuthenticatedUser seller,
                                             @Valid @RequestBody ReplaceRequest request) {
        return ResponseEntity.ok(profileService.replace(seller.getId(), request));
    }

    @PatchMapping("/seller/profile")
    public ResponseEntity<Response> patch(@AuthenticationPrincipal AuthenticatedUser seller,
                                           @RequestBody JsonNode body) {
        if (!body.isObject()) throw new BadRequestException("PATCH body must be a JSON object");
        for (String field : new String[]{"storeName", "email", "description", "tags"}) {
            if (body.has(field) && body.get(field).isNull()) {
                throw new BadRequestException(field + " cannot be null when supplied");
            }
        }
        PatchRequest request;
        try {
            request = objectMapper.convertValue(body, PatchRequest.class);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("PATCH body contains invalid values");
        }
        Set<ConstraintViolation<PatchRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) throw new ConstraintViolationException(violations);
        return ResponseEntity.ok(profileService.patch(seller.getId(), request));
    }
}
