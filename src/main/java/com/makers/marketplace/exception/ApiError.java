package com.makers.marketplace.exception;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        List<FieldValidationError> fieldErrors,
        Map<String, String> errors
) {
    public record FieldValidationError(String field, String message) {}

    public static ApiError of(int status, String error, String code, String message, String path) {
        return new ApiError(Instant.now(), status, error, code, message, path, List.of(), Map.of());
    }

    public static ApiError ofValidation(int status, String error, String code, String message,
                                        String path, List<FieldValidationError> fieldErrors) {
        Map<String, String> errors = fieldErrors.stream().collect(java.util.stream.Collectors.toMap(
                FieldValidationError::field, FieldValidationError::message, (first, ignored) -> first));
        return new ApiError(Instant.now(), status, error, code, message, path, fieldErrors, errors);
    }
}
