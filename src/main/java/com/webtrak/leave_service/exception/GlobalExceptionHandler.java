package com.webtrak.leave_service.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.webtrak.leave_service.dto.response.ApiResponse;
import com.webtrak.leave_service.dto.response.ApiStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /* ---------------- VALIDATION ERRORS ---------------- */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationErrors(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(err ->
                        errors.put(err.getField(), err.getDefaultMessage())
                );

        return ResponseEntity.badRequest().body(
                new ApiResponse<>(
                        new ApiStatus(400, "VALIDATION_ERROR"),
                        "Invalid request data",
                        errors
                )
        );
    }

    /* ---------------- BAD REQUEST ---------------- */

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(
            IllegalArgumentException ex
    ) {
        return ResponseEntity.badRequest().body(
                new ApiResponse<>(
                        new ApiStatus(400, "BAD_REQUEST"),
                        ex.getMessage(),
                        null
                )
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex
    ) {
        String message = "Malformed request payload";

        Throwable cause = ex.getCause();
        if (cause instanceof InvalidFormatException ife
                && ife.getTargetType().isEnum()
                && !ife.getPath().isEmpty()) {

            Object[] allowed = ife.getTargetType().getEnumConstants();

            message = "Invalid value for field '" +
                    ife.getPath().get(0).getFieldName() +
                    "'. Allowed values are: " +
                    java.util.Arrays.stream(allowed)
                            .map(Object::toString)
                            .collect(Collectors.joining(", "));
        }

        return ResponseEntity.badRequest().body(
                new ApiResponse<>(
                        new ApiStatus(400, "BAD_REQUEST"),
                        message,
                        null
                )
        );
    }

    /* ---------------- NOT FOUND ---------------- */

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleEntityNotFound(
            EntityNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ApiResponse<>(
                        new ApiStatus(404, "NOT_FOUND"),
                        ex.getMessage(),
                        null
                )
        );
    }

    /* ---------------- SECURITY ---------------- */

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(
            AccessDeniedException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                new ApiResponse<>(
                        new ApiStatus(403, "FORBIDDEN"),
                        "You are not allowed to perform this action",
                        null
                )
        );
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ApiResponse<Object>> handleSecurityException(
            SecurityException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                new ApiResponse<>(
                        new ApiStatus(403, "FORBIDDEN"),
                        ex.getMessage(),
                        null
                )
        );
    }

    /* ---------------- DATA CONFLICT ---------------- */

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ApiResponse<>(
                        new ApiStatus(409, "CONFLICT"),
                        "Request violates data constraints",
                        null
                )
        );
    }

    /* ---------------- BUSINESS RULE VIOLATION ---------------- */

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalState(
            IllegalStateException ex
    ) {
        return ResponseEntity.unprocessableEntity().body(
                new ApiResponse<>(
                        new ApiStatus(422, "BUSINESS_ERROR"),
                        ex.getMessage(),
                        null
                )
        );
    }

    /* ---------------- FALLBACK ---------------- */

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception ex) {

        ex.printStackTrace(); // replace with logger later

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ApiResponse<>(
                        new ApiStatus(500, "INTERNAL_ERROR"),
                        "Internal server error",
                        null
                )
        );
    }
}
