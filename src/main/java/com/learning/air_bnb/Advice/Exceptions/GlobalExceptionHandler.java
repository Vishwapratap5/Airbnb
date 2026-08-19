package com.learning.air_bnb.Advice.Exceptions;

import com.learning.air_bnb.Advice.Advice.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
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
