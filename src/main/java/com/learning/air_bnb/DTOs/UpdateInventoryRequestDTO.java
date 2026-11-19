package com.learning.air_bnb.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UpdateInventoryRequestDTO {
    private BigDecimal surgeFactor;
    private Boolean closed;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
