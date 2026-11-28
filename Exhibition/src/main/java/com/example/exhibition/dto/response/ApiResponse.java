package com.example.exhibition.dto.response;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Map<String, String> errors,
        int httpStatus
) {

    public static <T> ApiResponse<T> success(String message, T data, HttpStatus status) {
        return new ApiResponse<>(true, message, data, null, status.value());
    }

    public static <T> ApiResponse<T> error(
            String message,
            Map<String, String> errors,
            HttpStatus status
    ) {
        Map<String, String> safeErrors = errors == null ? null : Map.copyOf(errors);
        return new ApiResponse<>(false, message, null, safeErrors, status.value());
    }

    public ResponseEntity<ApiResponse<T>> toResponseEntity() {
        return ResponseEntity.status(HttpStatusCode.valueOf(httpStatus)).body(this);
    }
}
