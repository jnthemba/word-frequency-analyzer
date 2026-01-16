package com.anva.tech.word_frequency_analyzer.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Provides standardized error responses across all REST endpoints using Problem Details
 *
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String TIMESTAMP_KEY = "timestamp";
    private static final String ERRORS_KEY = "errors";


    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        log.warn("Failed to read HTTP message: {}", ex.getMessage());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid request content. Please ensure the request body is valid JSON."
        );

        problemDetail.setTitle("Malformed JSON");
        problemDetail.setProperty(ERRORS_KEY, ex.getLocalizedMessage());
        problemDetail.setProperty(TIMESTAMP_KEY, Instant.now());

        return ResponseEntity.badRequest().body(problemDetail);
    }

   /**
    * Handles validation errors for request body parameters.
    * Returns Problem Detail with field-level error details.
    *
    * @param ex the validation exception
    * @return ProblemDetail with 400 BAD_REQUEST status
    */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        log.warn("Validation error occurred: {}", ex.getMessage());

        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError fieldError) {
                fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
            } else {
                fieldErrors.put(error.getObjectName(), error.getDefaultMessage());
            }
        });

        String detail = "Request validation failed. See 'errors' for details.";

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                detail
        );

        problemDetail.setTitle("Validation Error");
        problemDetail.setProperty(TIMESTAMP_KEY, Instant.now());
        problemDetail.setProperty(ERRORS_KEY, fieldErrors);

        return ResponseEntity.badRequest().body(problemDetail);
    }

    /**
     * Handles IllegalArgumentException thrown
     * @param ex the illegal argument exception
     * @return ProblemDetail with 400 BAD_REQUEST status
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("Illegal argument error: {}", ex.getMessage());

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        problemDetail.setTitle("Invalid Request");
        problemDetail.setProperty(TIMESTAMP_KEY, Instant.now());
        problemDetail.setProperty(ERRORS_KEY, ex.getLocalizedMessage());

        return ResponseEntity.badRequest().body(problemDetail);
    }

    /**
     * Catches all other unhandled exceptions.
     * Returns generic error response without exposing internal details.
     *
     * @param ex the unhandled exception
     * @return ProblemDetail with 500 INTERNAL_SERVER_ERROR status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGenericException(Exception ex) {
        log.error("Unexpected error occurred", ex);

        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred while processing your request"
        );

        problemDetail.setTitle("Internal Server Error");
        problemDetail.setProperty(TIMESTAMP_KEY, Instant.now());
        problemDetail.setProperty(ERRORS_KEY, ex.getLocalizedMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }
}