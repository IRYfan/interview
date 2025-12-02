package com.example.weatherapi.interview.exception;

import com.example.weatherapi.interview.dto.ErrorResponse;
import org.hibernate.exception.DataException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

/**
 * Global exception handler for REST endpoints, providing user-friendly and consistent error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InvalidMetricException.class)
    public ResponseEntity<ErrorResponse> handleInvalidMetric(InvalidMetricException ex, WebRequest request) {
        log.warn("Invalid metric requested: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidDateRangeException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDateRange(InvalidDateRangeException ex, WebRequest request) {
        log.warn("Invalid date range: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, WebRequest request) {
        String message = String.format("Invalid value '%s' for parameter '%s'. Expected format: %s", ex.getValue(), ex.getName(), getExpectedFormat(ex.getRequiredType()));
        log.warn("Type mismatch: {}", message);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException ex, WebRequest request) {
        log.warn("Unreadable request: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid request body. Use yyyy-MM-dd format for dates.", request);
    }

    @ExceptionHandler({DataException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> handleNumericOverflow(Exception ex, WebRequest request) {
        String root = getRootCauseMessage(ex);
        String rootLower = root == null ? "" : root.toLowerCase();

        String message;
        if (rootLower.contains("numeric field overflow")) {
            // All reading "value" columns are precision=10, scale=2 per JPA mapping
            message = "Numeric field overflow: value exceeds allowed precision/scale (precision=10, scale=2). " + "Please round to 2 decimal places and ensure total digits do not exceed 10.";
        } else if (rootLower.contains("out of range") || rootLower.contains("cannot cast") || rootLower.contains("invalid input syntax")) {
            message = "Invalid numeric value provided. Ensure values are within supported range and format (e.g., 2 decimal places).";
        } else {
            message = "Invalid data detected at the database level. Please verify numeric values and formats.";
        }

        log.warn("Data error detected: {} | rootCause={} | exceptionClass={}", ex.getMessage(), root, ex.getClass().getName());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        log.warn("Illegal argument: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        log.error("Unexpected error occurred", ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again later.", request);
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message, WebRequest request) {
        ErrorResponse error = ErrorResponse.builder().timestamp(Instant.now()).status(status.value()).error(status.getReasonPhrase()).message(message).path(request.getDescription(false).replace("uri=", "")).build();
        return ResponseEntity.status(status).body(error);
    }

    /**
     * Get user-friendly format based on the metric type.
     * @param type is the metric type class, controlled by MetricType enum
     * @return
     */
    private String getExpectedFormat(Class<?> type) {
        if (type == null) return "unknown";
        if (type.getName().contains("LocalDate")) return "yyyy-MM-dd (e.g., 2025-01-15)";
        if (type.getName().contains("UUID")) return "UUID (e.g., 550e8400-e29b-41d4-a716-446655440000)";
        return type.getSimpleName();
    }

    /**
     * Helper method to extract the root cause message from a Throwable.
     *
     * @param t is the throwable to be analyzed
     * @return
     */
    private String getRootCauseMessage(Throwable t) {
        Throwable root = t;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root.getMessage();
    }
}
