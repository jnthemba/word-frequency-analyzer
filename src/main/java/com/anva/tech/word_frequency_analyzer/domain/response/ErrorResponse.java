package com.anva.tech.word_frequency_analyzer.domain.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Standard error response schema for API documentation
 * Represents the structure returned by the GlobalExceptionHandler
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Standard error response following RFC 7807 Problem Details")
public class ErrorResponse {

    @Schema(description = "URI reference that identifies the problem type", example = "about:blank")
    private String type;

    @Schema(description = "Short, human-readable summary of the problem type",
            example = "Bad Request")
    private String title;

    @Schema(description = "HTTP status code", example = "400")
    private Integer status;

    @Schema(description = "Human-readable explanation specific to this occurrence",
            example = "The request could not be processed")
    private String detail;

    @Schema(description = "URI reference that identifies the specific occurrence of the problem",
            example = "/api/word-frequency/word")
    private String instance;

    @Schema(description = "Timestamp when the error occurred",
            example = "2026-01-16T14:08:35.513Z")
    private Instant timestamp;

    @Schema(description = "Additional error details (field validation errors or error messages)")
    private Object errors;

    /**
     * Example schema for 400 Bad Request errors (validation errors, malformed JSON, etc.)
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "BadRequestError", description = "Error response for 400 Bad Request")
    public static class BadRequestError {
        @Schema(description = "URI reference that identifies the problem type", example = "about:blank")
        private String type;

        @Schema(description = "Short, human-readable summary of the problem type", example = "Validation Error")
        private String title;

        @Schema(description = "HTTP status code", example = "400")
        private Integer status;

        @Schema(description = "Human-readable explanation specific to this occurrence",
                example = "Request validation failed. See 'errors' for details.")
        private String detail;

        @Schema(description = "URI reference that identifies the specific occurrence of the problem",
                example = "/api/word-frequency/word")
        private String instance;

        @Schema(description = "Timestamp when the error occurred", example = "2026-01-16T14:08:35.513Z")
        private Instant timestamp;

        @Schema(description = "Map of field names to their validation error messages",
                example = "{\"text\": \"must not be blank\", \"word\": \"must not be blank\"}")
        private Object errors;
    }

    /**
     * Example schema for 500 Internal Server Error
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "InternalServerError", description = "Error response for 500 Internal Server Error")
    public static class InternalServerError {
        @Schema(description = "URI reference that identifies the problem type", example = "about:blank")
        private String type;

        @Schema(description = "Short, human-readable summary of the problem type", example = "Internal Server Error")
        private String title;

        @Schema(description = "HTTP status code", example = "500")
        private Integer status;

        @Schema(description = "Human-readable explanation specific to this occurrence",
                example = "An unexpected error occurred while processing your request")
        private String detail;

        @Schema(description = "URI reference that identifies the specific occurrence of the problem",
                example = "/api/word-frequency/word")
        private String instance;

        @Schema(description = "Timestamp when the error occurred", example = "2026-01-16T14:08:35.513Z")
        private Instant timestamp;

        @Schema(description = "Error message", example = "NullPointerException: null")
        private Object errors;
    }
}

