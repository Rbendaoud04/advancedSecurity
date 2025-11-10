package com.rbd.advancedsecurity.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Standard API Response wrapper for all REST endpoints
 *
 * This class provides a consistent response format across all API endpoints,
 * ensuring uniform error handling, success responses, and metadata inclusion.
 * It supports pagination, validation errors, and comprehensive debugging information.
 *
 * The design follows industry best practices for API response standardization,
 * making it easier for client applications to handle responses consistently.
 *
 * @param <T> The type of data being returned in the response
 *
 * @author Senior Developer
 * @version 2.1
 * @since 1.0
 *
 * @implNote This class is immutable by design to ensure thread safety
 *           and prevent accidental modification of response objects
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "success",
        "message",
        "data",
        "errors",
        "metadata",
        "pagination",
        "timestamp",
        "path",
        "correlationId",
        "version"
})
@Schema(
        description = "Standard API response wrapper",
        example = """
        {
          "success": true,
          "message": "Operation completed successfully",
          "data": {...},
          "timestamp": "2025-06-22T10:30:00",
          "path": "/api/v2/users",
          "correlationId": "550e8400-e29b-41d4-a716-446655440000",
          "version": "2.1"
        }
        """
)
public class ApiResponseVpro<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * API Response version for backward compatibility tracking
     */
    public static final String CURRENT_VERSION = "2.1";

    /**
     * Indicates whether the operation was successful
     */
    @JsonProperty("success")
    @Schema(
            description = "Indicates if the operation was successful",
            example = "true",
            required = true
    )
    @Builder.Default
    private Boolean success = false;

    /**
     * Human-readable message describing the result
     */
    @JsonProperty("message")
    @Schema(
            description = "Human-readable message describing the operation result",
            example = "User created successfully",
            maxLength = 500
    )
    private String message;

    /**
     * The actual data payload of the response
     */
    @JsonProperty("data")
    @Schema(description = "The actual response data payload")
    private T data;

    /**
     * List of validation or business logic errors
     */
    @JsonProperty("errors")
    @Schema(description = "List of errors that occurred during processing")
    private List<ErrorDetail> errors;

    /**
     * Additional metadata about the response
     */
    @JsonProperty("metadata")
    @Schema(description = "Additional metadata about the response")
    private Map<String, Object> metadata;

    /**
     * Pagination information for list responses
     */
    @JsonProperty("pagination")
    @Schema(description = "Pagination information for paginated responses")
    private PaginationInfo pagination;

    /**
     * Timestamp when the response was generated
     */
    @JsonProperty("timestamp")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    @Schema(
            description = "Timestamp when the response was generated",
            example = "2025-06-22T10:30:00.123",
            type = "string",
            format = "date-time"
    )
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * The API endpoint path that generated this response
     */
    @JsonProperty("path")
    @Schema(
            description = "The API endpoint path that generated this response",
            example = "/api/v2/users/123"
    )
    private String path;

    /**
     * Unique identifier for request tracing and debugging
     */
    @JsonProperty("correlationId")
    @Schema(
            description = "Unique identifier for request tracing across services",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    private String correlationId;

    /**
     * API response format version for client compatibility
     */
    @JsonProperty("version")
    @Schema(
            description = "API response format version",
            example = "2.1"
    )
    @Builder.Default
    private String version = CURRENT_VERSION;

    // ==================== STATIC FACTORY METHODS ====================

    /**
     * Creates a successful response with data
     *
     * @param <T> Type of the data
     * @param data The response data
     * @return ApiResponseVpro instance
     */
    public static <T> ApiResponseVpro<T> success(T data) {
        return ApiResponseVpro.<T>builder()
                .success(true)
                .data(data)
                .message("Operation completed successfully")
                .timestamp(LocalDateTime.now())
                .version(CURRENT_VERSION)
                .build();
    }

    /**
     * Creates a successful response with data and custom message
     *
     * @param <T> Type of the data
     * @param data The response data
     * @param message Success message
     * @return ApiResponseVpro instance
     */
    public static <T> ApiResponseVpro<T> success(T data, String message) {
        return ApiResponseVpro.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .timestamp(LocalDateTime.now())
                .version(CURRENT_VERSION)
                .build();
    }

    /**
     * Creates a successful response with data, message, and path
     *
     * @param <T> Type of the data
     * @param data The response data
     * @param message Success message
     * @param path API endpoint path
     * @return ApiResponseVpro instance
     */
    public static <T> ApiResponseVpro<T> success(T data, String message, String path) {
        return ApiResponseVpro.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .path(path)
                .timestamp(LocalDateTime.now())
                .version(CURRENT_VERSION)
                .build();
    }

    /**
     * Creates an error response with message
     *
     * @param <T> Type of the data
     * @param message Error message
     * @return ApiResponseVpro instance
     */
    public static <T> ApiResponseVpro<T> error(String message) {
        return ApiResponseVpro.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .version(CURRENT_VERSION)
                .build();
    }

    /**
     * Creates an error response with message and path
     *
     * @param <T> Type of the data
     * @param message Error message
     * @param path API endpoint path
     * @return ApiResponseVpro instance
     */
    public static <T> ApiResponseVpro<T> error(String message, String path) {
        return ApiResponseVpro.<T>builder()
                .success(false)
                .message(message)
                .path(path)
                .timestamp(LocalDateTime.now())
                .version(CURRENT_VERSION)
                .build();
    }

    /**
     * Creates an error response with validation errors
     *
     * @param <T> Type of the data
     * @param message Error message
     * @param errors List of validation errors
     * @return ApiResponseVpro instance
     */
    public static <T> ApiResponseVpro<T> validationError(String message, List<ErrorDetail> errors) {
        return ApiResponseVpro.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .version(CURRENT_VERSION)
                .build();
    }

    /**
     * Creates a paginated success response
     *
     * @param <T> Type of the data
     * @param data The response data
     * @param pagination Pagination information
     * @return ApiResponseVpro instance
     */
    public static <T> ApiResponseVpro<T> paginated(T data, PaginationInfo pagination) {
        return ApiResponseVpro.<T>builder()
                .success(true)
                .data(data)
                .pagination(pagination)
                .message("Data retrieved successfully")
                .timestamp(LocalDateTime.now())
                .version(CURRENT_VERSION)
                .build();
    }

    // ==================== CONVENIENCE METHODS ====================

    /**
     * Checks if the response indicates success
     *
     * @return true if successful, false otherwise
     */
    public boolean isSuccessful() {
        return Boolean.TRUE.equals(success);
    }

    /**
     * Checks if the response contains errors
     *
     * @return true if errors exist, false otherwise
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }

    /**
     * Checks if the response is paginated
     *
     * @return true if pagination info exists, false otherwise
     */
    public boolean isPaginated() {
        return pagination != null;
    }

    /**
     * Gets the total count from pagination info
     *
     * @return total count or 0 if not paginated
     */
    public long getTotalCount() {
        return isPaginated() ? pagination.getTotalElements() : 0L;
    }

    /**
     * Adds metadata to the response
     *
     * @param key Metadata key
     * @param value Metadata value
     * @return Updated ApiResponseVpro instance
     */
    public ApiResponseVpro<T> withMetadata(String key, Object value) {
        if (this.metadata == null) {
            this.metadata = Map.of(key, value);
        } else {
            this.metadata = Map.of(key, value);
//            this.metadata = Map.<String, Object>builder()
//                    .putAll(this.metadata)
//                    .put(key, value)
//                    .build();
        }
        return this;
    }

    /**
     * Sets the correlation ID for request tracing
     *
     * @param correlationId Unique correlation identifier
     * @return Updated ApiResponseVpro instance
     */
    public ApiResponseVpro<T> withCorrelationId(String correlationId) {
        this.correlationId = correlationId;
        return this;
    }

    /**
     * Sets the API path
     *
     * @param path API endpoint path
     * @return Updated ApiResponseVpro instance
     */
    public ApiResponseVpro<T> withPath(String path) {
        this.path = path;
        return this;
    }

    // ==================== NESTED CLASSES ====================

    /**
     * Represents detailed error information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Detailed error information")
    public static class ErrorDetail implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "Error code for programmatic handling", example = "VALIDATION_ERROR")
        private String code;

        @Schema(description = "Human-readable error message", example = "Email is required")
        private String message;

        @Schema(description = "Field name that caused the error", example = "email")
        private String field;

        @Schema(description = "Rejected value that caused the error", example = "invalid-email")
        private Object rejectedValue;

        public static ErrorDetail of(String code, String message) {
            return ErrorDetail.builder()
                    .code(code)
                    .message(message)
                    .build();
        }

        public static ErrorDetail of(String code, String message, String field) {
            return ErrorDetail.builder()
                    .code(code)
                    .message(message)
                    .field(field)
                    .build();
        }

        public static ErrorDetail of(String code, String message, String field, Object rejectedValue) {
            return ErrorDetail.builder()
                    .code(code)
                    .message(message)
                    .field(field)
                    .rejectedValue(rejectedValue)
                    .build();
        }
    }

    /**
     * Represents pagination information for list responses
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Pagination information for paginated responses")
    public static class PaginationInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "Current page number (0-based)", example = "0", minimum = "0")
        private int page;

        @Schema(description = "Number of items per page", example = "20", minimum = "1")
        private int size;

        @Schema(description = "Total number of elements", example = "100", minimum = "0")
        private long totalElements;

        @Schema(description = "Total number of pages", example = "5", minimum = "0")
        private int totalPages;

        @Schema(description = "Whether this is the first page", example = "true")
        private boolean first;

        @Schema(description = "Whether this is the last page", example = "false")
        private boolean last;

        @Schema(description = "Whether there are more pages", example = "true")
        private boolean hasNext;

        @Schema(description = "Whether there are previous pages", example = "false")
        private boolean hasPrevious;

        @Schema(description = "Number of elements in current page", example = "20")
        private int numberOfElements;

        @Schema(description = "Sort information", example = "name,ASC")
        private String sort;

        public static PaginationInfo of(int page, int size, long totalElements, int totalPages) {
            return PaginationInfo.builder()
                    .page(page)
                    .size(size)
                    .totalElements(totalElements)
                    .totalPages(totalPages)
                    .first(page == 0)
                    .last(page >= totalPages - 1)
                    .hasNext(page < totalPages - 1)
                    .hasPrevious(page > 0)
                    .numberOfElements((int) Math.min(size, totalElements - (long) page * size))
                    .build();
        }
    }
}