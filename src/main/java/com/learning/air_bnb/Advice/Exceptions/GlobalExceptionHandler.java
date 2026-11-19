package com.learning.air_bnb.Advice.Exceptions;

import com.learning.air_bnb.Advice.Advice.ApiResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import io.jsonwebtoken.JwtException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleException(ResourceNotFoundException e) {

        HttpStatus status = HttpStatus.NOT_FOUND;

        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e.getMessage(), status));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleInternalServerError(Exception e) {
        System.out.println("🔥 GENERIC HANDLER");
        System.out.println("Exception class: " + e.getClass().getName());
        System.out.println("Is JwtException: " + (e instanceof JwtException));
        System.out.println("Cause: " + e.getCause());

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e.getMessage(), status));
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiResponse<?>> handleJwtException(JwtException e) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
            return ResponseEntity
                    .status(status)
                    .body(buildErrorResponse(e.getMessage(), status));

    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthenticationException(AuthenticationException e) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e.getMessage(), status));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthorizationException(AccessDeniedException e) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e.getMessage(), status));
    }

    @ExceptionHandler(UnAuthorizedException.class)
    public ResponseEntity<ApiResponse<?>> handleUnAuthorizedException(UnAuthorizedException e) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e.getMessage(), status));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationException(MethodArgumentNotValidException ex) {

        String cleanMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getField() + " : " + fieldError.getDefaultMessage())
                .collect(Collectors.joining(", ")); // Joins multiple errors with commas

        // Fallback if the list is somehow empty
        if (cleanMessage.isEmpty()) {
            cleanMessage = "Validation failed";
        }

        HttpStatus status = HttpStatus.BAD_REQUEST;

        // 2. Pass the clean message string instead of the exception object
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(cleanMessage, status));

    }

    private ApiResponse<?> buildErrorResponse(String message,HttpStatus status) {

        LocalDateTime now = LocalDateTime.now();

        ExceptionFormat exception = new ExceptionFormat();
        exception.setMessage(message);
        exception.setTimestamp(now);
        exception.setStatus(status);

        return new ApiResponse<>(
                false,
                "Error",
                    now,
                null,
                exception
        );
    }





}
