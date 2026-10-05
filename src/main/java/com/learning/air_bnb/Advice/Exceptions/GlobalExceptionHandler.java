package com.learning.air_bnb.Advice.Exceptions;

import com.learning.air_bnb.Advice.Advice.ApiResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import io.jsonwebtoken.JwtException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleException(ResourceNotFoundException e) {

        HttpStatus status = HttpStatus.NOT_FOUND;

        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e, status));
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
                .body(buildErrorResponse(e, status));
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiResponse<?>> handleJwtException(JwtException e) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
            return ResponseEntity
                    .status(status)
                    .body(buildErrorResponse(e, status));

    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthenticationException(AuthenticationException e) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e, status));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAuthorizationException(AccessDeniedException e) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e, status));
    }

    @ExceptionHandler(UnAuthorizedException.class)
    public ResponseEntity<ApiResponse<?>> handleUnAuthorizedException(UnAuthorizedException e) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        return ResponseEntity
                .status(status)
                .body(buildErrorResponse(e, status));
    }


    private ApiResponse<?> buildErrorResponse(Exception e,HttpStatus status) {

        LocalDateTime now = LocalDateTime.now();

        ExceptionFormat exception = new ExceptionFormat();
        exception.setMessage(e.getMessage());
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
