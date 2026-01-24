package com.scrum.srumapp.shared.web.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper for successful responses.
 * Provides a standardized format for all API responses.
 *
 * @param <T> The type of data in the response
 */
@Schema(description = "Generic API response wrapper")
public record ApiResponse<T>(
        @Schema(description = "Indicates if the operation was successful", example = "true")
        boolean success,
        @Schema(description = "Response message", example = "Operation successful")
        String message,
        @Schema(description = "Response data payload")
        T data,
        @Schema(description = "Response timestamp")
        LocalDateTime timestamp
) {
    public ApiResponse(T data) {
        this(true, "Operation successful", data, LocalDateTime.now());
    }

    public ApiResponse(String message, T data) {
        this(true, message, data, LocalDateTime.now());
    }

    public ApiResponse(boolean success, String message, T data) {
        this(success, message, data, LocalDateTime.now());
    }

    /**
     * Creates a successful response with data
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data);
    }

    /**
     * Creates a successful response with custom message and data
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(message, data);
    }

    /**
     * Creates a successful response with only a message (no data)
     */
    public static ApiResponse<java.lang.Void> success(String message) {
        return new ApiResponse<>(true, message, null, LocalDateTime.now());
    }
}
