package com.learning.air_bnb.Advice.Exceptions;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ExceptionFormat {
    private String message;
    private HttpStatus status;
    private LocalDateTime timestamp;
}
